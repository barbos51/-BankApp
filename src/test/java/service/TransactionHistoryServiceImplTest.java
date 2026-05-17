package service;

import org.example.dto.transactionDto.TransactionDto;
import org.example.exception.AccessDeniedException;
import org.example.exception.ResourceNotFoundException;
import org.example.models.*;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.example.service.impl.TransactionHistoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionHistoryServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private TransactionHistoryServiceImpl transactionHistoryService;

    private User user;
    private User otherUser;
    private User admin;
    private Account account;
    private Account otherAccount;
    private Transaction incomingTransaction;
    private Transaction outgoingTransaction;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setRole(UserRole.ROLE_USER);

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setRole(UserRole.ROLE_USER);

        admin = new User();
        admin.setId(99L);
        admin.setRole(UserRole.ROLE_ADMIN);

        account = new Account();
        account.setId(10L);
        account.setAccountNumber("ACC123");
        account.setUser(user);

        otherAccount = new Account();
        otherAccount.setId(20L);
        otherAccount.setAccountNumber("OTHER456");
        otherAccount.setUser(otherUser);

        incomingTransaction = new Transaction();
        incomingTransaction.setId(100L);
        incomingTransaction.setFromAccount(otherAccount);
        incomingTransaction.setToAccount(account);
        incomingTransaction.setAmount(new BigDecimal("500"));

        outgoingTransaction = new Transaction();
        outgoingTransaction.setId(200L);
        outgoingTransaction.setFromAccount(account);
        outgoingTransaction.setToAccount(otherAccount);
        outgoingTransaction.setAmount(new BigDecimal("300"));
    }

    @Test
    void getTransactionById_ShouldReturn_WhenOwnerIsSender() {
        UserPrincipal principal = new UserPrincipal(user);

        when(transactionRepository.findById(100L))
                .thenReturn(Optional.of(incomingTransaction));

        TransactionDto result = transactionHistoryService.getTransactionById(100L, principal);

        assertNotNull(result);
        assertEquals(100L, result.getId());
    }

    @Test
    void getTransactionById_ShouldReturn_WhenOwnerIsReceiver() {
        UserPrincipal principal = new UserPrincipal(otherUser);

        when(transactionRepository.findById(100L))
                .thenReturn(Optional.of(incomingTransaction));

        TransactionDto result = transactionHistoryService.getTransactionById(100L, principal);

        assertNotNull(result);
        assertEquals(100L, result.getId());
    }

    @Test
    void getTransactionById_ShouldThrow_WhenNotOwner() {
        User thirdUser = new User();
        thirdUser.setId(3L);
        thirdUser.setRole(UserRole.ROLE_USER);

        UserPrincipal principal = new UserPrincipal(thirdUser);

        when(transactionRepository.findById(100L))
                .thenReturn(Optional.of(incomingTransaction));

        AccessDeniedException ex = assertThrows(
                AccessDeniedException.class,
                () -> transactionHistoryService.getTransactionById(100L, principal)
        );

        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    void getTransactionById_ShouldAllowAdmin() {
        UserPrincipal principal = new UserPrincipal(admin);

        when(transactionRepository.findById(100L))
                .thenReturn(Optional.of(incomingTransaction));

        TransactionDto result = transactionHistoryService.getTransactionById(100L, principal);

        assertNotNull(result);
    }

    @Test
    void getTransactionById_ShouldThrow_WhenNotFound() {
        UserPrincipal principal = new UserPrincipal(user);

        when(transactionRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> transactionHistoryService.getTransactionById(999L, principal)
        );

        assertEquals("Transaction not found", ex.getMessage());
    }

    @Test
    void getIncomingTransactions_ShouldReturnList() {
        UserPrincipal principal = new UserPrincipal(user);

        when(accountRepository.findByAccountNumber("ACC123"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.findByToAccount_AccountNumber("ACC123"))
                .thenReturn(List.of(incomingTransaction));

        List<TransactionDto> result = transactionHistoryService.getIncomingTransactions("ACC123", principal);

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getId());
    }

    @Test
    void getOutgoingTransactions_ShouldReturnList() {
        UserPrincipal principal = new UserPrincipal(user);

        when(accountRepository.findByAccountNumber("ACC123"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.findByFromAccount_AccountNumber("ACC123"))
                .thenReturn(List.of(outgoingTransaction));

        List<TransactionDto> result = transactionHistoryService.getOutgoingTransactions("ACC123", principal);

        assertEquals(1, result.size());
        assertEquals(200L, result.get(0).getId());
    }

    @Test
    void getTransactionsByAccountNumber_ShouldReturnAll() {
        UserPrincipal principal = new UserPrincipal(user);

        when(accountRepository.findByAccountNumber("ACC123"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.findByFromAccount_AccountNumberOrToAccount_AccountNumber("ACC123", "ACC123"))
                .thenReturn(List.of(incomingTransaction, outgoingTransaction));

        List<TransactionDto> result = transactionHistoryService.getTransactionsByAccountNumber("ACC123", principal);

        assertEquals(2, result.size());
    }

    @Test
    void getIncomingTransactions_ShouldThrow_WhenNotOwner() {
        UserPrincipal principal = new UserPrincipal(otherUser);

        when(accountRepository.findByAccountNumber("ACC123"))
                .thenReturn(Optional.of(account));

        AccessDeniedException ex = assertThrows(
                AccessDeniedException.class,
                () -> transactionHistoryService.getIncomingTransactions("ACC123", principal)
        );

        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    void getIncomingTransactions_ShouldAllowAdmin() {
        UserPrincipal principal = new UserPrincipal(admin);

        when(accountRepository.findByAccountNumber("ACC123"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.findByToAccount_AccountNumber("ACC123"))
                .thenReturn(List.of(incomingTransaction));

        List<TransactionDto> result = transactionHistoryService.getIncomingTransactions("ACC123", principal);

        assertEquals(1, result.size());
    }
}
