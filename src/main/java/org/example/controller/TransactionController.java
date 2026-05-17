package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.example.dto.transactionDto.CreateTransactionDto;
import org.example.dto.transactionDto.TransactionDto;
import org.example.models.UserPrincipal;
import org.example.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
@PreAuthorize("hasAnyRole('USER', 'PREMIUM_USER', 'VIP_USER')")
@RestController
@RequestMapping("api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Operation(summary = "Transfer money between accounts", responses = {
            @ApiResponse(responseCode = "201", description = "Transfer successful"),
            @ApiResponse(responseCode = "400", description = "Bad request (insufficient funds, account closed)"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PostMapping("/transfer")
    public ResponseEntity<TransactionDto> transferTransaction(
            @RequestBody CreateTransactionDto transactionDto,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return new ResponseEntity<>(
                transactionService.transfer(transactionDto, userPrincipal),
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "Deposit money to account", responses = {
            @ApiResponse(responseCode = "201", description = "Deposit successful"),
            @ApiResponse(responseCode = "400", description = "Bad request (account closed)"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PostMapping("/deposit")
    public ResponseEntity<TransactionDto> depositTransaction(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return new ResponseEntity<>(
                transactionService.deposit(accountNumber, amount, userPrincipal),
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "Withdraw money from account", responses = {
            @ApiResponse(responseCode = "201", description = "Withdraw successful"),
            @ApiResponse(responseCode = "400", description = "Bad request (insufficient funds, account closed)"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionDto> withdrawTransaction(
            @RequestParam String accountNumber,
            @RequestParam BigDecimal amount,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        return new ResponseEntity<>(
                transactionService.withdraw(accountNumber, amount, userPrincipal),
                HttpStatus.CREATED
        );
    }
}