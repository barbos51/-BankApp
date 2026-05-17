package org.example.service.processor;

import org.example.models.Account;
import org.example.models.Transaction;
import org.example.models.TransactionStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class TransactionProcessor {
    public Transaction createTransaction(
            Account from,
            Account to,
            BigDecimal amount,
            TransactionStatus status,
            String description
    )
    {
        Transaction transaction = new Transaction();
        transaction.setFromAccount(from);
        transaction.setToAccount(to);
        transaction.setAmount(amount);
        transaction.setStatus(status);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setDescription(description);

        return transaction;
    }
}
