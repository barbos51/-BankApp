package org.example.service;

import org.example.dto.accountDto.AccountDto;
import org.example.dto.accountDto.CreateAccountDto;
import org.example.models.UserPrincipal;

import java.util.List;

public interface AccountService {
    AccountDto createAccount(CreateAccountDto accountDto, UserPrincipal userPrincipal);
    AccountDto getAccountById(Long id, UserPrincipal userPrincipal);
    List<AccountDto> getAllAccounts(UserPrincipal userPrincipal);
    void closeAccount(Long id, UserPrincipal userPrincipal);
}
