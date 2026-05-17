package org.example.service;

import org.example.dto.userDto.*;

import java.util.List;

public interface UserService {

    List<UserDto> getAllUsers();

    UserDto updateUser(Long id, UpdateUserDto updateUserDto);

    void closeUser(Long id);

    void changePassword(Long id,ChangePasswordDto changePasswordDto);
}
