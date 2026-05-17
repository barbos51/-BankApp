package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.example.dto.accountDto.AccountDto;
import org.example.dto.accountDto.CreateAccountDto;
import org.example.models.UserPrincipal;
import org.example.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "Get account by ID", responses = {
            @ApiResponse(responseCode = "200", description = "Account found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AccountDto> getAccountById(@PathVariable Long id,
                                                     @AuthenticationPrincipal UserPrincipal userPrincipal) {
        AccountDto accountDto = accountService.getAccountById(id, userPrincipal);
        return ResponseEntity.ok(accountDto);
    }

    @Operation(summary = "Get all accounts for current user")
    @GetMapping
    public ResponseEntity<List<AccountDto>> getAllAccounts(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok(accountService.getAllAccounts(userPrincipal));
    }

    @Operation(summary = "Create a new account", responses = {
            @ApiResponse(responseCode = "201", description = "Account created"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'PREMIUM_USER', 'VIP_USER')")
    public ResponseEntity<AccountDto> createAccount(@RequestBody CreateAccountDto accountDto,
                                                    @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return new ResponseEntity<>(accountService.createAccount(accountDto, userPrincipal), HttpStatus.CREATED);
    }

    @Operation(summary = "Close account by ID", responses = {
            @ApiResponse(responseCode = "204", description = "Account closed"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @DeleteMapping("/{id}/close")
    public ResponseEntity<Void> closeAccount(@PathVariable Long id,
                                             @AuthenticationPrincipal UserPrincipal userPrincipal) {
        accountService.closeAccount(id, userPrincipal);
        return ResponseEntity.noContent().build();
    }
}
