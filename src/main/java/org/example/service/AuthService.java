package org.example.service;

import org.example.dto.authDto.AuthToken;
import org.example.dto.authDto.LoginDto;
import org.example.dto.userDto.CreateUserDto;

public interface AuthService {

    AuthToken register(CreateUserDto createUserDto);
    AuthToken login(LoginDto loginDto);
    String logout();

}
