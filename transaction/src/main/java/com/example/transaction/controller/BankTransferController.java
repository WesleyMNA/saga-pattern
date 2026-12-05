package com.example.transaction.controller;

import com.example.transaction.dto.CreateTransferRequest;
import com.example.transaction.dto.TransferResponse;
import com.example.transaction.entity.BankTransfer;
import com.example.transaction.service.BankTransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/transfers")
public class BankTransferController {

    private final BankTransferService bankTransferService;

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(@Valid @RequestBody CreateTransferRequest request) {
        BankTransfer transfer = bankTransferService.createTransfer(
                request.sourceAccountNumber(),
                request.destinationAccountNumber(),
                request.amount()
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(transfer.getId())
                .toUri();
        return ResponseEntity.created(location).body(toResponse(transfer));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> getTransfer(@PathVariable UUID id) {
        return ResponseEntity.ok(toResponse(bankTransferService.getTransfer(id)));
    }

    private TransferResponse toResponse(BankTransfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getSourceAccountNumber(),
                transfer.getDestinationAccountNumber(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getFailureReason(),
                transfer.getCreatedAt(),
                transfer.getUpdatedAt()
        );
    }
}
