package service;

import org.example.models.Account;
import org.example.models.RoleBenefit;
import org.example.models.User;
import org.example.models.UserRole;
import org.example.repository.AccountRepository;
import org.example.service.impl.UserUpgradeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserUpgradeServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private UserUpgradeServiceImpl userUpgradeService;

    private User user;
    private Account account;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setRole(UserRole.ROLE_USER);

        account = new Account();
        account.setId(10L);
        account.setCreditLimit(BigDecimal.ZERO);
        account.setCreditUsed(BigDecimal.ZERO);
        account.setBonus(false);

        user.setAccounts(List.of(account));
    }

    @Test
    void checkAndUpgrade_ShouldNotUpgrade_WhenTurnoverBelowThreshold() {
        user.setTurnover(new BigDecimal("5000"));

        userUpgradeService.checkAndUpgrade(user);

        assertEquals(UserRole.ROLE_USER, user.getRole());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void checkAndUpgrade_ShouldUpgradeToPremium_WhenTurnoverReached() {
        user.setTurnover(new BigDecimal("10000"));

        userUpgradeService.checkAndUpgrade(user);

        assertEquals(UserRole.ROLE_PREMIUM_USER, user.getRole());
    }

    @Test
    void checkAndUpgrade_ShouldUpgradeToVip_WhenTurnoverReached() {
        user.setRole(UserRole.ROLE_PREMIUM_USER);
        user.setTurnover(new BigDecimal("100000"));

        userUpgradeService.checkAndUpgrade(user);

        assertEquals(UserRole.ROLE_VIP_USER, user.getRole());
    }

    @Test
    void checkAndUpgrade_ShouldNotDowngrade_WhenAlreadyVip() {
        user.setRole(UserRole.ROLE_VIP_USER);
        user.setTurnover(BigDecimal.ZERO);

        userUpgradeService.checkAndUpgrade(user);

        assertEquals(UserRole.ROLE_VIP_USER, user.getRole());
    }

    @Test
    void checkAndUpgrade_ShouldUpdateCreditLimit_OnUpgrade() {
        user.setTurnover(new BigDecimal("100000"));

        userUpgradeService.checkAndUpgrade(user);

        assertEquals(UserRole.ROLE_PREMIUM_USER, user.getRole());
        assertEquals(
                RoleBenefit.ROLE_PREMIUM_USER.getCreditLimit(),
                account.getCreditLimit()
        );
        verify(accountRepository, atLeastOnce()).save(account);
    }
}
