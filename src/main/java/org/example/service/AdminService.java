package org.example.service;

import org.example.dto.userDto.CreateUserByAdminDto;
import org.example.dto.userDto.UserDto;
import org.example.models.UserPrincipal;
import org.example.models.UserRole;

public interface AdminService {

    UserDto getUserById(Long id);

    UserDto createUser(CreateUserByAdminDto createUserByAdminDto,
                       UserPrincipal userPrincipal);

    UserDto changeUserRole(Long id, UserRole userRole, UserPrincipal userPrincipal);
}
