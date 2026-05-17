package org.example.service.impl;

import org.example.models.*;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.example.exception.ResourceNotFoundException;
import org.example.service.BonusAccountService;
import org.example.service.processor.TransactionProcessor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class BonusAccountServiceImpl implements BonusAccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionProcessor transactionProcessor;

    public BonusAccountServiceImpl(AccountRepository accountRepository,
                                   TransactionRepository transactionRepository,
                                   TransactionProcessor transactionProcessor) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactionProcessor = transactionProcessor;
    }

    @Override
    public Account getOrCreateBonusAccount(User user) {
        return accountRepository.findByUserIdAndIsBonusTrue(user.getId())
                .orElseGet(() -> {
                    Account bonus = new Account();
                    bonus.setAccountNumber("BONUS_" + user.getId());
                    bonus.setUser(user);
                    bonus.setBalance(BigDecimal.ZERO);
                    bonus.setActive(true);
                    bonus.setBonus(true);
                    return accountRepository.save(bonus);
                });
    }

    @Transactional
    @Override
    public void processCashback(User user, BigDecimal transactionAmount) {
        if (user.isSystem()) {
            return;
        }

        RoleBenefit benefit = RoleBenefit.fromUserRole(user.getRole());
        BigDecimal cashbackRate = benefit.getCashbackRate();

        if (cashbackRate.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal cashbackAmount = transactionAmount.multiply(cashbackRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        if (cashbackAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        Account bonusAccount = getOrCreateBonusAccount(user);
        Account sysAccount = accountRepository.findByAccountNumber("SYSTEM")
                .orElseThrow(() -> new ResourceNotFoundException("System Account Not Found"));

        bonusAccount.setBalance(bonusAccount.getBalance().add(cashbackAmount));

        Transaction transaction = transactionProcessor.createTransaction(
                sysAccount,
                bonusAccount,
                cashbackAmount,
                TransactionStatus.SUCCESS,
                "Cashback"
        );

        accountRepository.save(bonusAccount);
        transactionRepository.save(transaction);
    }
}
