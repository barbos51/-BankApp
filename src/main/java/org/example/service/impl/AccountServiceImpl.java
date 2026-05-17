package org.example.service.impl;

import org.example.dto.accountDto.AccountDto;
import org.example.dto.accountDto.CreateAccountDto;
import org.example.mapper.AccountMapper;
import org.example.models.Account;
import org.example.models.User;
import org.example.models.UserPrincipal;
import org.example.models.UserRole;
import org.example.repository.AccountRepository;
import org.example.repository.UserRepository;
import org.example.exception.AccessDeniedException;
import org.example.exception.BadRequestException;
import org.example.exception.ResourceNotFoundException;
import org.example.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    @Override
    public AccountDto createAccount(CreateAccountDto accountDto, UserPrincipal userPrincipal) {
        User user = userPrincipal.getUser();

        if (user.isSystem()){
            throw new AccessDeniedException("Access denied");
        }
        String accountNumber = generateAccountNumber();

        Account account = AccountMapper.mapToAccount(accountDto, user, accountNumber);
        Account savedAccount = accountRepository.save(account);
        return AccountMapper.mapToAccountDto(savedAccount);
    }

    @Override
    public AccountDto getAccountById(Long id, UserPrincipal userPrincipal) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        User currentUser = userPrincipal.getUser();

        if ("SYSTEM".equals(account.getAccountNumber())) {
            throw new AccessDeniedException("Access denied");
        }

        if (currentUser.getRole() != UserRole.ROLE_ADMIN) {

            if (!account.getUser().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Access denied");
            }
        }

        return AccountMapper.mapToAccountDto(account);
    }

    @Override
    public List<AccountDto> getAllAccounts(UserPrincipal userPrincipal) {
        User user = userPrincipal.getUser();
        List<Account> accounts = (user.getRole() == UserRole.ROLE_ADMIN)
                ? accountRepository.findAll().stream()
                    .filter(a -> !"SYSTEM".equals(a.getAccountNumber()))
                    .toList()
                : accountRepository.findByUserId(user.getId());

        return accounts.stream().map(AccountMapper::mapToAccountDto)
                .collect(Collectors.toList());

    }

    @Override
    public void closeAccount(Long id, UserPrincipal principal) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        User currentUser = principal.getUser();

        if (!account.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        if ("SYSTEM".equals(account.getAccountNumber())) {
            throw new BadRequestException("Cannot close the system account!");
        }

        account.setActive(false);
        accountRepository.save(account);
    }


    private String generateAccountNumber() {
        String country = "UA";
        int checkDigits = (int)(Math.random()*90)+10;

        StringBuilder sb = new StringBuilder();

        for(int i = 0; i < 26; i++)
        {
            sb.append((int)(Math.random()*10));
        }
        return country + checkDigits + sb;
    }
}
