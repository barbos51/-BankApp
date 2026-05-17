package org.example.service;

import org.example.dto.transactionDto.TransactionDto;
import org.example.models.UserPrincipal;

import java.util.List;

public interface TransactionHistoryService {
    TransactionDto getTransactionById(Long id, UserPrincipal userPrincipal);
    List<TransactionDto> getIncomingTransactions(String accountNumber, UserPrincipal userPrincipal);
    List<TransactionDto> getOutgoingTransactions(String accountNumber, UserPrincipal userPrincipal);
    List<TransactionDto> getTransactionsByAccountNumber(String accountNumber, UserPrincipal userPrincipal);
}
