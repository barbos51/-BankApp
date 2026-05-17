package org.example.service.impl;

import org.example.dto.transactionDto.CreateTransactionDto;
import org.example.dto.transactionDto.TransactionDto;
import org.example.mapper.TransactionMapper;
import org.example.models.*;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.example.repository.UserRepository;
import org.example.exception.AccessDeniedException;
import org.example.exception.BadRequestException;
import org.example.exception.ResourceNotFoundException;
import org.example.service.BonusAccountService;
import org.example.service.TransactionService;
import org.example.service.UserUpgradeService;
import org.example.service.processor.TransactionProcessor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionProcessor transactionProcessor;
    private final UserUpgradeService userUpgradeService;
    private final UserRepository userRepository;
    private final BonusAccountService bonusAccountService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  AccountRepository accountRepository,
                                  TransactionProcessor transactionProcessor,
                                  UserUpgradeService userUpgradeService,
                                  UserRepository userRepository,
                                  BonusAccountService bonusAccountService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.transactionProcessor = transactionProcessor;
        this.userUpgradeService = userUpgradeService;
        this.userRepository = userRepository;
        this.bonusAccountService = bonusAccountService;
    }

    private void ensureAccountOwner(Account account, User user) {
        if (!account.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }
    }

    private void ensureAccountActive(Account account) {
        if (!account.isActive()) {
            throw new BadRequestException("Account is closed");
        }
    }

    private Account getSystemAccount() {
        return accountRepository.findByAccountNumber("SYSTEM")
                .orElseThrow(() -> new ResourceNotFoundException("System Account Not Found"));
    }

    @Transactional
    @Override
    public TransactionDto transfer(CreateTransactionDto dto, UserPrincipal principal) {

        User user = principal.getUser();

        Account fromAccount = accountRepository.findByAccountNumber(dto.getFromAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        ensureAccountOwner(fromAccount, user);
        ensureAccountActive(fromAccount);

        Account toAccount = accountRepository.findByAccountNumber(dto.getToAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("To account not found"));
        ensureAccountActive(toAccount);

        BigDecimal amount = dto.getAmount();

        if (!hasEnoughAvailable(fromAccount, amount)) {
            throw new BadRequestException("Insufficient funds");
        }

        BigDecimal actualMoney = debitWithCredit(fromAccount, amount);
        toAccount.setBalance(toAccount.getBalance().add(amount));

        Transaction transaction = transactionProcessor.createTransaction(
                fromAccount,
                toAccount,
                amount,
                TransactionStatus.SUCCESS,
                dto.getDescription() != null ? dto.getDescription() : "Transfer"
        );

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        transactionRepository.save(transaction);

        updateUserTurnover(fromAccount.getUser(), actualMoney);
        updateUserTurnover(toAccount.getUser(), amount);
        bonusAccountService.processCashback(fromAccount.getUser(), actualMoney);

        return TransactionMapper.mapToTransactionDto(transaction);
    }

    @Transactional
    @Override
    public TransactionDto deposit(String accountNumber, BigDecimal amount, UserPrincipal principal) {

        User user = principal.getUser();

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        ensureAccountOwner(account, user);
        ensureAccountActive(account);

        Account sysAccount = getSystemAccount();

        BigDecimal remaining = repayCredit(account, amount);
        account.setBalance(account.getBalance().add(remaining));

        Transaction transaction = transactionProcessor.createTransaction(
                sysAccount,
                account,
                amount,
                TransactionStatus.SUCCESS,
                "Deposit"
        );

        accountRepository.save(account);
        transactionRepository.save(transaction);

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            updateUserTurnover(account.getUser(), remaining);
        }

        return TransactionMapper.mapToTransactionDto(transaction);
    }

    @Transactional
    @Override
    public TransactionDto withdraw(String accountNumber, BigDecimal amount, UserPrincipal principal) {

        User user = principal.getUser();

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        ensureAccountOwner(account, user);
        ensureAccountActive(account);

        if (!hasEnoughAvailable(account, amount)) {
            throw new BadRequestException("Insufficient funds");
        }

        Account sysAccount = getSystemAccount();

        BigDecimal actualMoney = debitWithCredit(account, amount);

        Transaction transaction = transactionProcessor.createTransaction(
                account,
                sysAccount,
                amount,
                TransactionStatus.SUCCESS,
                "Withdraw"
        );

        accountRepository.save(account);
        transactionRepository.save(transaction);

        updateUserTurnover(account.getUser(), actualMoney);
        bonusAccountService.processCashback(account.getUser(), actualMoney);

        return TransactionMapper.mapToTransactionDto(transaction);
    }

    private void updateUserTurnover(User user, BigDecimal amount) {
        if (user.isSystem()) {
            return;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        user.setTurnover(user.getTurnover().add(amount));
        userUpgradeService.checkAndUpgrade(user);
        userRepository.save(user);
    }

    private boolean hasEnoughAvailable(Account account, BigDecimal amount) {
        BigDecimal available = account.getBalance()
                .add(account.getCreditLimit().subtract(account.getCreditUsed()));
        return available.compareTo(amount) >= 0;
    }

    private BigDecimal debitWithCredit(Account account, BigDecimal amount) {
        BigDecimal balance = account.getBalance();
        BigDecimal actualMoney = balance.min(amount);
        BigDecimal creditPart = amount.subtract(actualMoney);

        if (creditPart.compareTo(BigDecimal.ZERO) > 0) {
            account.setCreditUsed(account.getCreditUsed().add(creditPart));
        }
        account.setBalance(balance.subtract(actualMoney));
        return actualMoney;
    }

    private BigDecimal repayCredit(Account account, BigDecimal amount) {
        BigDecimal creditUsed = account.getCreditUsed();
        if (creditUsed.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal repay = amount.min(creditUsed);
            account.setCreditUsed(creditUsed.subtract(repay));
            return amount.subtract(repay);
        }
        return amount;
    }
}