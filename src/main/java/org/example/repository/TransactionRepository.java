package org.example.repository;

import org.example.models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByToAccount_AccountNumber(String accountNumber);
    List<Transaction> findByFromAccount_AccountNumber(String accountNumber);
    List<Transaction> findByFromAccount_AccountNumberOrToAccount_AccountNumber(String fromAccountNumber, String toAccountNumber);
}
