package service;

import org.example.dto.transactionDto.CreateTransactionDto;
import org.example.exception.BadRequestException;
import org.example.models.*;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.example.repository.UserRepository;
import org.example.service.BonusAccountService;
import org.example.service.UserUpgradeService;
import org.example.service.impl.TransactionServiceImpl;
import org.example.service.processor.TransactionProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionProcessor transactionProcessor;

    @Mock
    private UserUpgradeService userUpgradeService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BonusAccountService bonusAccountService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User fromUser;
    private User toUser;
    private Account fromAccount;
    private Account toAccount;
    private Account sysAccount;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        fromUser = new User();
        fromUser.setId(1L);
        fromUser.setRole(UserRole.ROLE_USER);
        fromUser.setSystem(false);
        fromUser.setTurnover(BigDecimal.ZERO);

        toUser = new User();
        toUser.setId(2L);
        toUser.setRole(UserRole.ROLE_USER);
        toUser.setSystem(false);
        toUser.setTurnover(BigDecimal.ZERO);

        fromAccount = new Account();
        fromAccount.setId(10L);
        fromAccount.setAccountNumber("FROM123");
        fromAccount.setBalance(new BigDecimal("1000"));
        fromAccount.setCreditLimit(BigDecimal.ZERO);
        fromAccount.setCreditUsed(BigDecimal.ZERO);
        fromAccount.setActive(true);
        fromAccount.setUser(fromUser);

        toAccount = new Account();
        toAccount.setId(20L);
        toAccount.setAccountNumber("TO456");
        toAccount.setBalance(BigDecimal.ZERO);
        toAccount.setActive(true);
        toAccount.setUser(toUser);

        sysAccount = new Account();
        sysAccount.setId(99L);
        sysAccount.setAccountNumber("SYSTEM");
        sysAccount.setBalance(BigDecimal.ZERO);
        sysAccount.setActive(true);

        principal = mock(UserPrincipal.class);
        when(principal.getUser()).thenReturn(fromUser);

        lenient().when(transactionProcessor.createTransaction(any(), any(), any(), any(), any()))
                .thenAnswer(invocation -> {
                    Transaction t = new Transaction();
                    t.setId(1L);
                    t.setFromAccount(invocation.getArgument(0));
                    t.setToAccount(invocation.getArgument(1));
                    t.setAmount(invocation.getArgument(2));
                    t.setStatus(invocation.getArgument(3));
                    t.setDescription(invocation.getArgument(4));
                    t.setTransactionDate(LocalDateTime.now());
                    return t;
                });
    }

    @Test
    void transfer_ShouldTransferSuccessfully() {
        CreateTransactionDto dto = new CreateTransactionDto();
        dto.setFromAccountNumber("FROM123");
        dto.setToAccountNumber("TO456");
        dto.setAmount(new BigDecimal("500"));
        dto.setDescription("Test transfer");

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("TO456"))
                .thenReturn(Optional.of(toAccount));

        transactionService.transfer(dto, principal);

        assertEquals(new BigDecimal("500"), fromAccount.getBalance());
        assertEquals(new BigDecimal("500"), toAccount.getBalance());

        verify(accountRepository).save(fromAccount);
        verify(accountRepository).save(toAccount);
        verify(transactionRepository).save(any(Transaction.class));
        verify(bonusAccountService).processCashback(fromUser, new BigDecimal("500"));
    }

    @Test
    void transfer_ShouldThrow_WhenInsufficientFunds() {
        CreateTransactionDto dto = new CreateTransactionDto();
        dto.setFromAccountNumber("FROM123");
        dto.setToAccountNumber("TO456");
        dto.setAmount(new BigDecimal("99999"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("TO456"))
                .thenReturn(Optional.of(toAccount));

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> transactionService.transfer(dto, principal)
        );

        assertEquals("Insufficient funds", ex.getMessage());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void transfer_ShouldUseCredit_WhenBalanceInsufficient() {
        fromAccount.setBalance(new BigDecimal("200"));
        fromAccount.setCreditLimit(new BigDecimal("1000"));

        CreateTransactionDto dto = new CreateTransactionDto();
        dto.setFromAccountNumber("FROM123");
        dto.setToAccountNumber("TO456");
        dto.setAmount(new BigDecimal("500"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("TO456"))
                .thenReturn(Optional.of(toAccount));

        transactionService.transfer(dto, principal);

        assertEquals(BigDecimal.ZERO, fromAccount.getBalance());
        assertEquals(new BigDecimal("300"), fromAccount.getCreditUsed());
        assertEquals(new BigDecimal("500"), toAccount.getBalance());

        verify(bonusAccountService).processCashback(fromUser, new BigDecimal("200"));
    }

    @Test
    void transfer_ShouldThrow_WhenTotalInsufficient() {
        fromAccount.setBalance(BigDecimal.ZERO);
        fromAccount.setCreditLimit(new BigDecimal("1000"));

        CreateTransactionDto dto = new CreateTransactionDto();
        dto.setFromAccountNumber("FROM123");
        dto.setToAccountNumber("TO456");
        dto.setAmount(new BigDecimal("1500"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("TO456"))
                .thenReturn(Optional.of(toAccount));

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> transactionService.transfer(dto, principal)
        );

        assertEquals("Insufficient funds", ex.getMessage());
    }

    @Test
    void transfer_ShouldUpdateTurnoverOnlyForOwnMoney() {
        fromAccount.setBalance(new BigDecimal("200"));
        fromAccount.setCreditLimit(new BigDecimal("1000"));

        CreateTransactionDto dto = new CreateTransactionDto();
        dto.setFromAccountNumber("FROM123");
        dto.setToAccountNumber("TO456");
        dto.setAmount(new BigDecimal("500"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("TO456"))
                .thenReturn(Optional.of(toAccount));

        transactionService.transfer(dto, principal);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, atLeastOnce()).save(userCaptor.capture());

        boolean fromUserSaved = userCaptor.getAllValues().stream()
                .anyMatch(u -> u.getId().equals(1L)
                        && u.getTurnover().equals(new BigDecimal("200")));
        boolean toUserSaved = userCaptor.getAllValues().stream()
                .anyMatch(u -> u.getId().equals(2L)
                        && u.getTurnover().equals(new BigDecimal("500")));

        assertTrue(fromUserSaved, "FromUser turnover should increase by 200 (own money)");
        assertTrue(toUserSaved, "ToUser turnover should increase by 500 (full amount)");
    }

    @Test
    void deposit_ShouldRepayCreditFirst() {
        fromAccount.setBalance(BigDecimal.ZERO);
        fromAccount.setCreditLimit(new BigDecimal("1000"));
        fromAccount.setCreditUsed(new BigDecimal("300"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("SYSTEM"))
                .thenReturn(Optional.of(sysAccount));

        transactionService.deposit("FROM123", new BigDecimal("500"), principal);

        assertEquals(BigDecimal.ZERO, fromAccount.getCreditUsed());
        assertEquals(new BigDecimal("200"), fromAccount.getBalance());
    }

    @Test
    void deposit_ShouldNotUpdateTurnover_WhenAllGoesToCredit() {
        fromAccount.setBalance(BigDecimal.ZERO);
        fromAccount.setCreditUsed(new BigDecimal("500"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("SYSTEM"))
                .thenReturn(Optional.of(sysAccount));

        transactionService.deposit("FROM123", new BigDecimal("300"), principal);

        assertEquals(new BigDecimal("200"), fromAccount.getCreditUsed());
        assertEquals(BigDecimal.ZERO, fromAccount.getBalance());

        verify(userRepository, never()).save(fromUser);
    }

    @Test
    void withdraw_ShouldUseCredit_WhenBalanceInsufficient() {
        fromAccount.setBalance(new BigDecimal("100"));
        fromAccount.setCreditLimit(new BigDecimal("500"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));
        when(accountRepository.findByAccountNumber("SYSTEM"))
                .thenReturn(Optional.of(sysAccount));

        transactionService.withdraw("FROM123", new BigDecimal("400"), principal);

        assertEquals(BigDecimal.ZERO, fromAccount.getBalance());
        assertEquals(new BigDecimal("300"), fromAccount.getCreditUsed());

        verify(bonusAccountService).processCashback(fromUser, new BigDecimal("100"));
    }

    @Test
    void withdraw_ShouldThrow_WhenTotalInsufficient() {
        fromAccount.setBalance(BigDecimal.ZERO);
        fromAccount.setCreditLimit(new BigDecimal("500"));

        when(accountRepository.findByAccountNumber("FROM123"))
                .thenReturn(Optional.of(fromAccount));

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> transactionService.withdraw("FROM123", new BigDecimal("999"), principal)
        );

        assertEquals("Insufficient funds", ex.getMessage());
    }
}
