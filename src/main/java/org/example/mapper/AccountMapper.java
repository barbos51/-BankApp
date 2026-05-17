package org.example.mapper;

import org.example.dto.accountDto.CreateAccountDto;
import org.example.models.Account;
import org.example.dto.accountDto.AccountDto;
import org.example.models.RoleBenefit;
import org.example.models.User;

import java.math.BigDecimal;

public class AccountMapper {
    public static Account mapToAccount(CreateAccountDto accountDto, User user, String accountNumber) {
        Account account = new Account();
        account.setBalance(accountDto.getBalance());
        account.setUser(user);
        account.setAccountNumber(accountNumber);
        account.setActive(true);
        account.setCreditLimit(RoleBenefit.fromUserRole(user.getRole()).getCreditLimit());
        account.setCreditUsed(BigDecimal.ZERO);
        account.setBonus(false);

        return account;
    }

    public static AccountDto mapToAccountDto(Account account) {
        AccountDto accountDto = new AccountDto(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getCreditLimit(),
                account.getCreditUsed(),
                account.isBonus()
        );

        return accountDto;
    }
}
