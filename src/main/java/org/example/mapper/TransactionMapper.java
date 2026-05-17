package org.example.mapper;

import org.example.dto.transactionDto.CreateTransactionDto;
import org.example.dto.transactionDto.TransactionDto;
import org.example.models.Account;
import org.example.models.Transaction;

public class TransactionMapper {

    public static TransactionDto mapToTransactionDto(Transaction transaction) {
        TransactionDto transactionDto = new TransactionDto(
          transaction.getId(),
          transaction.getFromAccount().getAccountNumber(),
          transaction.getToAccount().getAccountNumber(),
          transaction.getAmount(),
          transaction.getDescription(),
          transaction.getStatus(),
          transaction.getTransactionDate()
        );

        return transactionDto;
    }
}
