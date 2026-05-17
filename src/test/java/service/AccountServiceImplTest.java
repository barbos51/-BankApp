package service;

import org.example.dto.accountDto.AccountDto;
import org.example.dto.accountDto.CreateAccountDto;
import org.example.exception.AccessDeniedException;
import org.example.exception.BadRequestException;
import org.example.models.Account;
import org.example.models.User;
import org.example.models.UserPrincipal;
import org.example.models.UserRole;
import org.example.repository.AccountRepository;
import org.example.repository.UserRepository;
import org.example.service.impl.AccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private User user;
    private UserPrincipal principal;
    private Account account;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setSystem(false);
        user.setRole(UserRole.ROLE_USER);

        principal = mock(UserPrincipal.class);
        when(principal.getUser()).thenReturn(user);

        account = new Account();
        account.setId(10L);
        account.setUser(user);
        account.setAccountNumber("UA123456789");
        account.setActive(true);
    }

    @Test
    void createAccount_ShouldCreateAccount() {

        CreateAccountDto dto = new CreateAccountDto();

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AccountDto result = accountService.createAccount(dto, principal);

        assertNotNull(result);

        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void createAccount_ShouldThrowException_WhenUserIsSystem() {

        user.setSystem(true);

        CreateAccountDto dto = new CreateAccountDto();

        AccessDeniedException ex = assertThrows(
                AccessDeniedException.class,
                () -> accountService.createAccount(dto, principal)
        );

        assertEquals("Access denied", ex.getMessage());

        verify(accountRepository, never()).save(any());
    }

    @Test
    void getAccountById_ShouldReturnAccount_WhenOwner() {

        when(accountRepository.findById(10L))
                .thenReturn(Optional.of(account));

        AccountDto result = accountService.getAccountById(10L, principal);

        assertNotNull(result);

        verify(accountRepository).findById(10L);
    }

    @Test
    void getAccountById_ShouldThrow_WhenNotOwner() {

        User otherUser = new User();
        otherUser.setId(99L);
        otherUser.setRole(UserRole.ROLE_USER);

        when(principal.getUser()).thenReturn(otherUser);

        when(accountRepository.findById(10L))
                .thenReturn(Optional.of(account));

        AccessDeniedException ex = assertThrows(
                AccessDeniedException.class,
                () -> accountService.getAccountById(10L, principal)
        );

        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    void getAccountById_ShouldAllowAdminAccess() {

        User admin = new User();
        admin.setId(2L);
        admin.setRole(UserRole.ROLE_ADMIN);

        when(principal.getUser()).thenReturn(admin);

        when(accountRepository.findById(10L))
                .thenReturn(Optional.of(account));

        AccountDto result = accountService.getAccountById(10L, principal);

        assertNotNull(result);

        verify(accountRepository).findById(10L);
    }

    @Test
    void getAccountById_ShouldThrow_WhenSystemAccount() {

        account.setAccountNumber("SYSTEM");

        when(accountRepository.findById(10L))
                .thenReturn(Optional.of(account));

        AccessDeniedException ex = assertThrows(
                AccessDeniedException.class,
                () -> accountService.getAccountById(10L, principal)
        );

        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    void getAllAccounts_ShouldReturnUserAccounts() {

        when(accountRepository.findByUserId(1L))
                .thenReturn(List.of(account));

        List<AccountDto> result = accountService.getAllAccounts(principal);

        assertEquals(1, result.size());

        verify(accountRepository).findByUserId(1L);
    }

    @Test
    void getAllAccounts_ShouldReturnAll_WhenAdmin() {

        User admin = new User();
        admin.setId(2L);
        admin.setRole(UserRole.ROLE_ADMIN);

        when(principal.getUser()).thenReturn(admin);

        when(accountRepository.findAll())
                .thenReturn(List.of(account));

        List<AccountDto> result = accountService.getAllAccounts(principal);

        assertEquals(1, result.size());

        verify(accountRepository).findAll();
    }

    @Test
    void getAllAccounts_ShouldFilterOutSystemAccount_WhenAdmin() {

        User admin = new User();
        admin.setId(2L);
        admin.setRole(UserRole.ROLE_ADMIN);

        when(principal.getUser()).thenReturn(admin);

        Account systemAccount = new Account();
        systemAccount.setAccountNumber("SYSTEM");

        when(accountRepository.findAll())
                .thenReturn(List.of(account, systemAccount));

        List<AccountDto> result = accountService.getAllAccounts(principal);

        assertEquals(1, result.size());

        verify(accountRepository).findAll();
    }

    @Test
    void closeAccount_ShouldDeactivateAccount() {

        when(accountRepository.findById(10L))
                .thenReturn(Optional.of(account));

        accountService.closeAccount(10L, principal);

        assertFalse(account.isActive());

        verify(accountRepository).save(account);
    }

    @Test
    void closeAccount_ShouldThrow_WhenNotOwner() {

        User otherUser = new User();
        otherUser.setId(99L);
        otherUser.setRole(UserRole.ROLE_USER);

        when(principal.getUser()).thenReturn(otherUser);

        when(accountRepository.findById(10L))
                .thenReturn(Optional.of(account));

        AccessDeniedException ex = assertThrows(
                AccessDeniedException.class,
                () -> accountService.closeAccount(10L, principal)
        );

        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    void closeAccount_ShouldThrow_WhenSystemAccount() {

        account.setAccountNumber("SYSTEM");

        when(accountRepository.findById(10L))
                .thenReturn(Optional.of(account));

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> accountService.closeAccount(10L, principal)
        );

        assertEquals("Cannot close the system account!", ex.getMessage());
    }
}