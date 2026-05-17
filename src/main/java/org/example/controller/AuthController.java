package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.example.dto.authDto.AuthToken;
import org.example.dto.authDto.LoginDto;
import org.example.dto.userDto.CreateUserDto;
import org.example.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/auth")

public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register a new user", responses = {
            @ApiResponse(responseCode = "201", description = "User registered"),
            @ApiResponse(responseCode = "409", description = "User already exists")
    })
    @PostMapping("/register")
    public ResponseEntity<AuthToken> register(@RequestBody CreateUserDto createUserDto) {
        AuthToken authToken = authService.register(createUserDto);
        return new ResponseEntity<>(authToken, HttpStatus.CREATED);
    }

    @Operation(summary = "Login user", responses = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthToken> login(@RequestBody LoginDto loginDto) {
        AuthToken authToken = authService.login(loginDto);
        return new ResponseEntity<>(authToken, HttpStatus.OK);
    }

    @Operation(summary = "Logout user")
    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        authService.logout();
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
