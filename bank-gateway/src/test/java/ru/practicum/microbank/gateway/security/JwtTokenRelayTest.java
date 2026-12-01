package ru.practicum.microbank.gateway.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class JwtTokenRelayTest {

    private final JwtTokenRelayGatewayFilterFactory factory =
            new JwtTokenRelayGatewayFilterFactory();

    private final GatewayFilterChain chain = mock(GatewayFilterChain.class);

    @AfterEach
    void clearContext() {
        // ReactiveSecurityContextHolder хранит контекст в Reactor Context,
        // но на всякий случай чистим, чтобы тесты не влияли друг на друга.
        ReactiveSecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Токен из SecurityContext попадает в исходящий заголовок Authorization")
    void apply_shouldRelayTokenFromSecurityContext() {
        String token = "test-token-123";
        // нет заголовка AUTHORIZATION
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/test").build());

        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain capturingChain = serverWebExchange -> {
            captured.set(serverWebExchange);
            return Mono.empty();
        };

        GatewayFilter filter = factory.apply(new Object());

        Mono<Void> result = filter.filter(exchange, capturingChain)
                .contextWrite(
                        ReactiveSecurityContextHolder.withSecurityContext(
                                Mono.just(buildSecurityContextWithJwt(token)))
                );

        StepVerifier.create(result).verifyComplete();

        assertThat(captured.get().getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .isEqualTo("Bearer " + token);
    }

    private static SecurityContext buildSecurityContextWithJwt(String tokenValue) {
        JwtAuthenticationToken auth = new JwtAuthenticationToken(jwt(tokenValue));
        return new SecurityContextImpl(auth);
    }

    private static Jwt jwt(String tokenValue) {
        return Jwt.withTokenValue(tokenValue)
                .header("alg", "none")
                .claim("sub", "user")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
    }

    @Test
    @DisplayName("Если SecurityContext пуст, токен берётся из входящего заголовка")
    void apply_shouldRelayTokenFromHeader_whenSecurityContextEmpty() {
        String token = "test-token-456";
        // заполняем header
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/test")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain capturingChain = ex -> {
            captured.set(ex);
            return Mono.empty();
        };

        GatewayFilter filter = factory.apply(new Object());

        // не заполняем секьюрити контекст
        Mono<Void> result = filter.filter(exchange, capturingChain);

        StepVerifier.create(result).verifyComplete();

        assertThat(captured.get().getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .isEqualTo("Bearer " + token);
    }

    @Test
    @DisplayName("Если токена нет нигде — IllegalStateException")
    void apply_shouldFail_whenNoTokenAnywhere() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/test").build());

        GatewayFilter filter = factory.apply(new Object());

        Mono<Void> result = filter.filter(exchange, chain);

        StepVerifier.create(result)
                .expectErrorSatisfies(ex -> {
                    assertThat(ex).isInstanceOf(IllegalStateException.class);
                    assertThat(ex.getMessage())
                            .contains("JWT token not found in SecurityContext or Authorization header");
                })
                .verify();
    }
}
