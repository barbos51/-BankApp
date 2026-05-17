package org.example.service;

import org.example.models.Account;
import org.example.models.User;

import java.math.BigDecimal;

public interface BonusAccountService {
    Account getOrCreateBonusAccount(User user);
    void processCashback(User user, BigDecimal transactionAmount);
}
