package org.example.models;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public enum RoleBenefit {
    ROLE_USER(BigDecimal.ZERO, new BigDecimal("0.5")),
    ROLE_PREMIUM_USER(new BigDecimal("50000"), new BigDecimal("3.0")),
    ROLE_VIP_USER(new BigDecimal("200000"), new BigDecimal("7.0"));

    private final BigDecimal creditLimit;
    private final BigDecimal cashbackRate;

    private static final Map<UserRole, RoleBenefit> BY_USER_ROLE = new HashMap<>();

    static {
        BY_USER_ROLE.put(UserRole.ROLE_USER, ROLE_USER);
        BY_USER_ROLE.put(UserRole.ROLE_PREMIUM_USER, ROLE_PREMIUM_USER);
        BY_USER_ROLE.put(UserRole.ROLE_VIP_USER, ROLE_VIP_USER);
    }

    RoleBenefit(BigDecimal creditLimit, BigDecimal cashbackRate) {
        this.creditLimit = creditLimit;
        this.cashbackRate = cashbackRate;
    }

    public static RoleBenefit fromUserRole(UserRole role) {
        return BY_USER_ROLE.getOrDefault(role, ROLE_USER);
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public BigDecimal getCashbackRate() {
        return cashbackRate;
    }
}
