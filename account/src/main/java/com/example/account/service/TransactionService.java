package com.example.account.service;

import com.example.account.entity.Account;
import com.example.account.entity.Transaction;
import com.example.account.enums.TransactionType;
import com.example.account.exception.InvalidTransactionAmountException;
import com.example.account.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public Transaction registerDebit(Account account, BigDecimal amount) {
        return register(account, amount, TransactionType.DEBIT);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Transaction registerCredit(Account account, BigDecimal amount) {
        return register(account, amount, TransactionType.CREDIT);
    }

    private Transaction register(Account account, BigDecimal amount, TransactionType type) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidTransactionAmountException();
        }
        Transaction transaction = new Transaction(account, type, amount, LocalDateTime.now());
        return transactionRepository.save(transaction);
    }
}
