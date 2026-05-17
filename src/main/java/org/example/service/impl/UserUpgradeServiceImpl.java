package org.example.service.impl;

import org.example.models.Account;
import org.example.models.RoleBenefit;
import org.example.models.UpgradeThreshold;
import org.example.models.User;
import org.example.repository.AccountRepository;
import org.example.service.UserUpgradeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserUpgradeServiceImpl implements UserUpgradeService {

    private final AccountRepository accountRepository;

    public UserUpgradeServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    @Override
    public void checkAndUpgrade(User user) {
        for (UpgradeThreshold rule : UpgradeThreshold.values()) {
            if (user.getRole() == rule.getFromRole()
                    && user.getTurnover().compareTo(rule.getThreshold()) >= 0) {
                user.setRole(rule.getToRole());
                updateCreditLimits(user);
                break;
            }
        }
    }

    private void updateCreditLimits(User user) {
        RoleBenefit benefit = RoleBenefit.fromUserRole(user.getRole());
        for (Account account : user.getAccounts()) {
            if (!account.isBonus()) {
                account.setCreditLimit(benefit.getCreditLimit());
                accountRepository.save(account);
            }
        }
    }
}
