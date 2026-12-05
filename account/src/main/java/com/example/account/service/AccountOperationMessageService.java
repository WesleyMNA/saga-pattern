package com.example.account.service;

import com.example.account.exception.AccountNotFoundException;
import com.example.account.exception.InsufficientBalanceException;
import com.example.account.exception.InvalidTransactionAmountException;
import com.example.account.messaging.event.AccountCreditFailed;
import com.example.account.messaging.event.AccountCredited;
import com.example.account.messaging.event.AccountDebitFailed;
import com.example.account.messaging.event.AccountDebitReversalFailed;
import com.example.account.messaging.event.AccountDebitReversed;
import com.example.account.messaging.event.AccountDebited;
import com.example.account.messaging.event.CreditAccountRequested;
import com.example.account.messaging.event.DebitAccountRequested;
import com.example.account.messaging.event.ReverseDebitRequested;
import com.example.account.messaging.producer.AccountEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountOperationMessageService {

    private final AccountService accountService;
    private final AccountEventProducer eventProducer;

    public void debit(DebitAccountRequested command) {
        try {
            accountService.debit(command.accountNumber(), command.amount());
            eventProducer.publish(new AccountDebited(
                    command.transferId(),
                    command.correlationId(),
                    command.operationId(),
                    command.accountNumber(),
                    command.amount(),
                    LocalDateTime.now()
            ));
        } catch (AccountNotFoundException | InsufficientBalanceException | InvalidTransactionAmountException exception) {
            eventProducer.publish(new AccountDebitFailed(
                    command.transferId(),
                    command.correlationId(),
                    command.operationId(),
                    failureReason(exception),
                    LocalDateTime.now()
            ));
        }
    }

    public void credit(CreditAccountRequested command) {
        try {
            accountService.credit(command.accountNumber(), command.amount());
            eventProducer.publish(new AccountCredited(
                    command.transferId(),
                    command.correlationId(),
                    command.operationId(),
                    command.accountNumber(),
                    command.amount(),
                    LocalDateTime.now()
            ));
        } catch (AccountNotFoundException | InvalidTransactionAmountException exception) {
            eventProducer.publish(new AccountCreditFailed(
                    command.transferId(),
                    command.correlationId(),
                    command.operationId(),
                    failureReason(exception),
                    LocalDateTime.now()
            ));
        }
    }

    public void reverseDebit(ReverseDebitRequested command) {
        try {
            accountService.credit(command.accountNumber(), command.amount());
            eventProducer.publish(new AccountDebitReversed(
                    command.transferId(),
                    command.correlationId(),
                    command.operationId(),
                    command.accountNumber(),
                    command.amount(),
                    LocalDateTime.now()
            ));
        } catch (AccountNotFoundException | InvalidTransactionAmountException exception) {
            eventProducer.publish(new AccountDebitReversalFailed(
                    command.transferId(),
                    command.correlationId(),
                    command.operationId(),
                    failureReason(exception),
                    LocalDateTime.now()
            ));
        }
    }

    private String failureReason(RuntimeException exception) {
        log.warn("Account operation rejected: {}", exception.getMessage());
        return exception.getMessage();
    }
}
