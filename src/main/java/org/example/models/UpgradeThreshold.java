package org.example.models;

import java.math.BigDecimal;

import static org.example.models.UserRole.*;

public enum UpgradeThreshold {
    PREMIUM(ROLE_USER, ROLE_PREMIUM_USER, new BigDecimal("10000")),
    VIP(ROLE_PREMIUM_USER, ROLE_VIP_USER, new BigDecimal("100000"));

    private final UserRole fromRole;
    private final UserRole toRole;
    private final BigDecimal threshold;

    UpgradeThreshold(UserRole fromRole, UserRole toRole, BigDecimal threshold) {
        this.fromRole = fromRole;
        this.toRole = toRole;
        this.threshold = threshold;
    }

    public UserRole getFromRole() {
        return fromRole;
    }

    public UserRole getToRole() {
        return toRole;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }
}
