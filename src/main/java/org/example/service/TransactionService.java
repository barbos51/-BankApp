package org.example.service;

import org.example.dto.transactionDto.CreateTransactionDto;
import org.example.dto.transactionDto.TransactionDto;
import org.example.models.UserPrincipal;

import java.math.BigDecimal;

public interface TransactionService {
    TransactionDto transfer(CreateTransactionDto createTransactionDto, UserPrincipal userPrincipal);
    TransactionDto deposit(String accountNumber, BigDecimal amount, UserPrincipal userPrincipal);
    TransactionDto withdraw(String accountNumber, BigDecimal amount, UserPrincipal userPrincipal);
}
