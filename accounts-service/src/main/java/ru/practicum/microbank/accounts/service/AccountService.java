package ru.practicum.microbank.accounts.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import ru.practicum.microbank.accounts.dto.*;
import ru.practicum.microbank.accounts.event.AccountsEvent;
import ru.practicum.microbank.accounts.exception.AccountNotFoundException;
import ru.practicum.microbank.accounts.exception.LowBalanceException;
import ru.practicum.microbank.accounts.mapper.AccountMapper;
import ru.practicum.microbank.accounts.mapper.NameUtils;
import ru.practicum.microbank.accounts.mapper.UserMapper;
import ru.practicum.microbank.accounts.model.Account;
import ru.practicum.microbank.accounts.repository.AccountRepository;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@Validated
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;

    public AccountService(AccountRepository accountRepository, AccountMapper accountMapper, UserMapper userMapper, ApplicationEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.userMapper = userMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public AccountInfo findByLogin(@NotBlank(message = "Логин не может быть пустым") String login) {
        return accountRepository.findByLogin(login)
                .map(accountMapper::toDto)
                .orElseThrow(() -> new AccountNotFoundException(login));
    }

    @Transactional
    public AccountInfo createAccountAndUser(@Valid @NotNull AccountInfoShort accountInfoShort) {
        AccountInfo existedAccount = null;
        try {
            existedAccount = findByLogin(accountInfoShort.login());
        } catch (AccountNotFoundException e) {
            log.info("Логин {} свободен, создаем нового пользователя... ", accountInfoShort.login());
        }
        if (existedAccount != null) {
            log.warn("Логин {} уже занят, новый пользователь создан не будет ", accountInfoShort.login());
            return existedAccount;
        }
        Account account = accountMapper.toEntity(accountInfoShort);
        // Создаем пользователя с нулевым балансом
        account.setBalance(BigDecimal.ZERO);
        Account saved = accountRepository.saveAndFlush(account);
        log.info("Создан пользователь и ЛС account_id={}, user_id={}, login={}",
                saved.getId(), saved.getUser().getId(), accountInfoShort.login());
        AccountInfo accountInfo = accountMapper.toDto(saved);
        log.trace("Публикуется событие на отправку уведомления ACCOUNT_CREATED");
        eventPublisher.publishEvent(new AccountsEvent(
                "ACCOUNT_CREATED",
                String.format("Создан счет для пользователя %s(%s). Баланс 0 рублей",
                        accountInfo.name(), accountInfo.login())
        ));
        return accountInfo;
    }

    @Transactional
    public AccountInfo updateAccount(@NotBlank(message = "Логин не может быть пустым") String login,
                                     @Valid @NotNull UpdateAccountRequest updateUserInfo) {

        Account account = accountRepository.findByLogin(login)
                .orElseThrow(() -> new AccountNotFoundException(login));

        log.info("Информация о пользователе {} обновляется на {}", account.getUser(), updateUserInfo);
        userMapper.updateUserFromDto(updateUserInfo, account.getUser());
        AccountInfo accountInfo = accountMapper.toDto(account);
        log.trace("Публикуется событие на отправку уведомления ACCOUNT_INFO_UPDATED");
        eventPublisher.publishEvent(new AccountsEvent(
                "ACCOUNT_INFO_UPDATED",
                String.format("Изменены данные пользователя %s: имя - %s, день рожденья - %s",
                        login, accountInfo.name(), accountInfo.birthday().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
        ));
        return accountInfo;
    }

    @Transactional(readOnly = true)
    public List<AccountInfoShort> getAccountInfoShorts() {
        return accountMapper.toDtoShortList(accountRepository.getAccountList());
    }

    @Transactional
    public UpdateBalanceResponse updateBalance(@NotBlank(message = "Логин не может быть пустым") String login,
                                               @Valid @NotNull UpdateBalanceRequest request) {
        Account targetAccount = accountRepository.findByLogin(login).orElseThrow(() -> new AccountNotFoundException(login));
        switch (request.action()) {
            case GET -> {
                if (request.sum().compareTo(targetAccount.getBalance()) > 0) {
                    throw new LowBalanceException(login);
                } else {
                    BigDecimal resultBalance = targetAccount.getBalance().subtract(request.sum());
                    targetAccount.setBalance(resultBalance);
                    return new UpdateBalanceResponse(login, resultBalance, request.sum(), request.action(),
                            String.format("Со счета успешно снято %s рублей", request.sum().toPlainString()));
                }
            }
            case PUT -> {
                BigDecimal resultBalance = targetAccount.getBalance().add(request.sum());
                targetAccount.setBalance(resultBalance);
                return new UpdateBalanceResponse(login, resultBalance, request.sum(), request.action(),
                        String.format("На счет успешно положено %s рублей", request.sum().toPlainString()));
            }
            default -> throw new UnsupportedOperationException("Неизвестная операция работы с наличными средствами");
        }
    }

    @Transactional
    public TransferResponse transfer(@Valid @NotNull TransferRequest request) {
        BigDecimal transferSum = request.sum();
        Account sourceAccount = accountRepository.findByLogin(request.fromAccountLogin()).orElseThrow(
                () -> new AccountNotFoundException(request.fromAccountLogin()));
        Account targetAccount = accountRepository.findByLogin(request.toAccountLogin()).orElseThrow(
                () -> new AccountNotFoundException(request.toAccountLogin()));
        if (transferSum.compareTo(sourceAccount.getBalance()) > 0) {
            throw new LowBalanceException(request.fromAccountLogin());
        }
        BigDecimal sourceAccResultBalance = sourceAccount.getBalance().subtract(transferSum);
        BigDecimal targetAccResultBalance = targetAccount.getBalance().add(transferSum);
        sourceAccount.setBalance(sourceAccResultBalance);
        targetAccount.setBalance(targetAccResultBalance);
        return new TransferResponse(
                request.sum(),
                request.toAccountLogin(),
                targetAccResultBalance,
                request.fromAccountLogin(),
                sourceAccResultBalance,
                String.format("Переведено %s рублей на счет %s", transferSum.toPlainString(),
                        NameUtils.combineName(targetAccount.getUser())));
    }
}
