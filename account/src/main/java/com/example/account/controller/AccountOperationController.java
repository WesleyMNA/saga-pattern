package com.example.account.controller;

import com.example.account.dto.AccountOperationRequest;
import com.example.account.dto.AccountOperationResponse;
import com.example.account.enums.TransactionType;
import com.example.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/accounts/{accountNumber}")
public class AccountOperationController {

    private final AccountService accountService;

    public AccountOperationController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/debit")
    public ResponseEntity<AccountOperationResponse> debit(
            @PathVariable String accountNumber,
            @Valid @RequestBody AccountOperationRequest request
    ) {
        accountService.debit(accountNumber, request.amount());
        return ResponseEntity.ok(toResponse(accountNumber, request, TransactionType.DEBIT));
    }

    @PostMapping("/credit")
    public ResponseEntity<AccountOperationResponse> credit(
            @PathVariable String accountNumber,
            @Valid @RequestBody AccountOperationRequest request
    ) {
        accountService.credit(accountNumber, request.amount());
        return ResponseEntity.ok(toResponse(accountNumber, request, TransactionType.CREDIT));
    }

    private AccountOperationResponse toResponse(
            String accountNumber,
            AccountOperationRequest request,
            TransactionType operationType
    ) {
        return new AccountOperationResponse(
                accountNumber,
                request.amount(),
                operationType,
                accountService.getBalance(accountNumber),
                LocalDateTime.now()
        );
    }
}
