package org.example.service.impl;

import org.example.dto.transactionDto.TransactionDto;
import org.example.mapper.TransactionMapper;
import org.example.models.*;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.example.exception.AccessDeniedException;
import org.example.exception.ResourceNotFoundException;
import org.example.service.TransactionHistoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionHistoryServiceImpl implements TransactionHistoryService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionHistoryServiceImpl(TransactionRepository transactionRepository,
                                         AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    private boolean isAdmin(User user) {
        return user.getRole() == UserRole.ROLE_ADMIN;
    }

    private void validateAccountOwner(Account account, User user) {
        if (!isAdmin(user) &&
                !account.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private Account getAccountAndCheckAccess(String accountNumber, User user) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        validateAccountOwner(account, user);
        return account;
    }

    @Override
    public TransactionDto getTransactionById(Long id, UserPrincipal principal) {

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        User user = principal.getUser();

        boolean isOwner =
                transaction.getFromAccount().getUser().getId().equals(user.getId()) ||
                        transaction.getToAccount().getUser().getId().equals(user.getId());

        if (!isAdmin(user) && !isOwner) {
            throw new AccessDeniedException("Access denied");
        }

        return TransactionMapper.mapToTransactionDto(transaction);
    }

    @Override
    public List<TransactionDto> getIncomingTransactions(String accountNumber, UserPrincipal principal) {

        User user = principal.getUser();

        Account account = getAccountAndCheckAccess(accountNumber, user);

        List<Transaction> transactions =
                transactionRepository.findByToAccount_AccountNumber(account.getAccountNumber());

        return transactions.stream()
                .map(TransactionMapper::mapToTransactionDto)
                .toList();
    }

    @Override
    public List<TransactionDto> getOutgoingTransactions(String accountNumber, UserPrincipal principal) {

        User user = principal.getUser();

        Account account = getAccountAndCheckAccess(accountNumber, user);

        List<Transaction> transactions =
                transactionRepository.findByFromAccount_AccountNumber(account.getAccountNumber());

        return transactions.stream()
                .map(TransactionMapper::mapToTransactionDto)
                .toList();
    }

    @Override
    public List<TransactionDto> getTransactionsByAccountNumber(String accountNumber, UserPrincipal principal) {

        User user = principal.getUser();

        Account account = getAccountAndCheckAccess(accountNumber, user);

        List<Transaction> transactions =
                transactionRepository
                        .findByFromAccount_AccountNumberOrToAccount_AccountNumber(
                                account.getAccountNumber(),
                                account.getAccountNumber()
                        );

        return transactions.stream()
                .map(TransactionMapper::mapToTransactionDto)
                .toList();
    }
}
