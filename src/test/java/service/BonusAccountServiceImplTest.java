package service;

import org.example.models.*;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.example.service.impl.BonusAccountServiceImpl;
import org.example.service.processor.TransactionProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BonusAccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionProcessor transactionProcessor;

    @InjectMocks
    private BonusAccountServiceImpl bonusAccountService;

    private User user;
    private Account sysAccount;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setRole(UserRole.ROLE_USER);
        user.setSystem(false);

        sysAccount = new Account();
        sysAccount.setAccountNumber("SYSTEM");
        sysAccount.setBalance(BigDecimal.ZERO);
    }

    @Test
    void getOrCreateBonusAccount_ShouldCreateNew_WhenNotExists() {
        when(accountRepository.findByUserIdAndIsBonusTrue(1L))
                .thenReturn(Optional.empty());

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = bonusAccountService.getOrCreateBonusAccount(user);

        assertNotNull(result);
        assertTrue(result.isBonus());
        assertEquals("BONUS_1", result.getAccountNumber());
        assertEquals(user, result.getUser());
        assertEquals(BigDecimal.ZERO, result.getBalance());

        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void getOrCreateBonusAccount_ShouldReturnExisting_WhenExists() {
        Account existingBonus = new Account();
        existingBonus.setId(99L);
        existingBonus.setBonus(true);
        existingBonus.setBalance(new BigDecimal("50"));

        when(accountRepository.findByUserIdAndIsBonusTrue(1L))
                .thenReturn(Optional.of(existingBonus));

        Account result = bonusAccountService.getOrCreateBonusAccount(user);

        assertEquals(existingBonus, result);
        assertEquals(new BigDecimal("50"), result.getBalance());

        verify(accountRepository, never()).save(any());
    }

    @Test
    void processCashback_ShouldSkip_WhenUserIsSystem() {
        user.setSystem(true);

        bonusAccountService.processCashback(user, new BigDecimal("1000"));

        verify(accountRepository, never()).findByAccountNumber(any());
        verify(transactionProcessor, never()).createTransaction(any(), any(), any(), any(), any());
    }

    @Test
    void processCashback_ShouldCalculateAndCreateTransaction() {
        Account bonusAccount = new Account();
        bonusAccount.setId(99L);
        bonusAccount.setBonus(true);
        bonusAccount.setBalance(BigDecimal.ZERO);

        Transaction transaction = new Transaction();
        transaction.setId(1L);

        when(accountRepository.findByUserIdAndIsBonusTrue(1L))
                .thenReturn(Optional.of(bonusAccount));

        when(accountRepository.findByAccountNumber("SYSTEM"))
                .thenReturn(Optional.of(sysAccount));

        when(transactionProcessor.createTransaction(
                sysAccount, bonusAccount, new BigDecimal("5.00"),
                TransactionStatus.SUCCESS, "Cashback"
        )).thenReturn(transaction);

        bonusAccountService.processCashback(user, new BigDecimal("1000"));

        assertEquals(new BigDecimal("5.00"), bonusAccount.getBalance());

        verify(accountRepository).save(bonusAccount);
        verify(transactionRepository).save(transaction);
    }
}
