package ru.practicum.microbank.accounts.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.reactive.function.client.ServletOAuth2AuthorizedClientExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    /**
     * Настраиваем OAuth2AuthorizedClientManager —
     * компонент, который умеет:
     * - создавать сервисный access token по Client Credentials Flow,
     * - обновлять его при истечении,
     * - хранить его в OAuth2AuthorizedClientService.
     * <p>
     * Здесь мы указываем, что accounts-service использует Client Credentials Flow,
     * поэтому включаем только clientCredentials().
     */
    @Bean
    public OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository clientRegistrationRepository,
            OAuth2AuthorizedClientService authorizedClientService
    ) {
        // Провайдер, который знает, как получать client_credentials токены
        OAuth2AuthorizedClientProvider authorizedClientProvider =
                OAuth2AuthorizedClientProviderBuilder.builder()
                        .clientCredentials()
                        .build();

        // Manager, который связывает client registrations и storage токенов
        AuthorizedClientServiceOAuth2AuthorizedClientManager manager =
                new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                        clientRegistrationRepository,
                        authorizedClientService
                );

        // Говорим менеджеру: для cash-service используем client_credentials
        manager.setAuthorizedClientProvider(authorizedClientProvider);
        return manager;
    }

    /**
     * WebClient для запросов account-service → notifications-service
     * <p>
     * Важный момент:
     * - этот WebClient автоматически добавляет Authorization: Bearer <service-token>
     * благодаря ServletOAuth2AuthorizedClientExchangeFilterFunction;
     * - вызывающий код не должен думать о токенах вручную.
     */
    @Bean
    public WebClient notificationsWebClient(
            OAuth2AuthorizedClientManager authorizedClientManager,
            @Value("${notifications.service.base-url}") String notificationsBaseUrl
    ) {
        // Фильтр, который автоматически:
        //  - получает сервисный access token (client_credentials),
        //  - обновляет его,
        //  - добавляет в Authorization заголовок.
        ServletOAuth2AuthorizedClientExchangeFilterFunction oauth2 =
                new ServletOAuth2AuthorizedClientExchangeFilterFunction(authorizedClientManager);

        // Указываем client-id клиента из application.yml:
        // Именно этот клиент будет использоваться для получения токена.
        oauth2.setDefaultClientRegistrationId("accounts-service");

        return WebClient.builder()
                .baseUrl(notificationsBaseUrl) // Базовый URL notifications-service
                .apply(oauth2.oauth2Configuration()) // Подключаем OAuth2 фильтр
                .build();
    }
}
