package com.example.account.service;

import com.example.account.entity.Account;
import com.example.account.exception.AccountAlreadyExistsException;
import com.example.account.exception.AccountNotFoundException;
import com.example.account.exception.InsufficientBalanceException;
import com.example.account.exception.InvalidTransactionAmountException;
import com.example.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    @Transactional
    public Account createAccount(String accountNumber, String ownerName) {
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountAlreadyExistsException(accountNumber);
        }

        var account = new Account(accountNumber, ownerName, BigDecimal.ZERO, LocalDateTime.now());
        return accountRepository.saveAndFlush(account);
    }

    @Transactional(readOnly = true)
    public Account getAccountByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(String accountNumber) {
        return getAccountByAccountNumber(accountNumber).getBalance();
    }

    @Transactional
    public void debit(String accountNumber, BigDecimal amount) {
        validateAmount(amount);
        Account account = findAccountForUpdate(accountNumber);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
        transactionService.registerDebit(account, amount);
    }

    @Transactional
    public void credit(String accountNumber, BigDecimal amount) {
        validateAmount(amount);
        Account account = findAccountForUpdate(accountNumber);
        account.setBalance(account.getBalance().add(amount));
        transactionService.registerCredit(account, amount);
    }

    private Account findAccountForUpdate(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidTransactionAmountException();
        }
    }
}
