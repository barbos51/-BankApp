package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.example.dto.transactionDto.TransactionDto;
import org.example.models.UserPrincipal;
import org.example.service.TransactionHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/transactions")
public class TransactionHistoryController {

    private final TransactionHistoryService transactionHistoryService;

    public TransactionHistoryController(TransactionHistoryService transactionHistoryService) {
        this.transactionHistoryService = transactionHistoryService;
    }

    @Operation(summary = "Get transaction by ID", responses = {
            @ApiResponse(responseCode = "200", description = "Transaction found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TransactionDto> getTransactionById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return ResponseEntity.ok(
                transactionHistoryService.getTransactionById(id, userPrincipal)
        );
    }

    @Operation(summary = "Get incoming transactions for account", responses = {
            @ApiResponse(responseCode = "200", description = "Transactions found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/incoming/{accountNumber}")
    public ResponseEntity<List<TransactionDto>> getIncomingTransactions(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return ResponseEntity.ok(
                transactionHistoryService.getIncomingTransactions(accountNumber, userPrincipal)
        );
    }

    @Operation(summary = "Get outgoing transactions for account", responses = {
            @ApiResponse(responseCode = "200", description = "Transactions found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/outgoing/{accountNumber}")
    public ResponseEntity<List<TransactionDto>> getOutgoingTransactions(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return ResponseEntity.ok(
                transactionHistoryService.getOutgoingTransactions(accountNumber, userPrincipal)
        );
    }

    @Operation(summary = "Get all transactions for account", responses = {
            @ApiResponse(responseCode = "200", description = "Transactions found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<TransactionDto>> getAccountTransactions(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return ResponseEntity.ok(
                transactionHistoryService.getTransactionsByAccountNumber(accountNumber, userPrincipal)
        );
    }
}
