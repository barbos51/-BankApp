package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.example.dto.userDto.ChangePasswordDto;
import org.example.dto.userDto.UpdateUserDto;
import org.example.dto.userDto.UserDto;
import org.example.mapper.UserMapper;
import org.example.models.UserPrincipal;
import org.example.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get current authenticated user")
    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {

        return ResponseEntity.ok(UserMapper.mapToUserDto(userPrincipal.getUser()));
    }

    @Operation(summary = "Get all users (admin only)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Update current user", responses = {
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/me/update")
    public ResponseEntity<UserDto> updateUser(@AuthenticationPrincipal UserPrincipal userPrincipal, @RequestBody UpdateUserDto userDto) {
        UserDto user = userService.updateUser(userPrincipal.getUser().getId(), userDto);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Change current user password", responses = {
            @ApiResponse(responseCode = "200", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Wrong password"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/me/changepassword")
    public ResponseEntity<Void> changePassword(@RequestBody ChangePasswordDto changePasswordDto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        userService.changePassword(userPrincipal.getUser().getId(), changePasswordDto);
        return ResponseEntity.ok().build();
    }

}
