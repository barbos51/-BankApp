package org.example.service.impl;

import org.example.dto.userDto.*;
import org.example.exception.AccessDeniedException;
import org.example.exception.ResourceNotFoundException;
import org.example.exception.UnauthorizedException;
import org.example.mapper.UserMapper;
import org.example.models.User;
import org.example.repository.UserRepository;
import org.example.service.UserService;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAllByIsSystemFalse();
        return users.stream().map(UserMapper::mapToUserDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public UserDto updateUser(Long id, UpdateUserDto updateUserDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist"));

        if (user.isSystem()){
            throw new AccessDeniedException("Access denied");
        }

        UserMapper.mapToUpdateUserDto(updateUserDto, user);
        return UserMapper.mapToUserDto(userRepository.save(user));
    }

    @Override
    public void closeUser(Long id) {
        User user =  userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist"));

        if (user.isSystem()){
            throw new AccessDeniedException("Access denied");
        }

        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    public void changePassword(Long id, ChangePasswordDto changePasswordDto) {
        User  user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist"));
        if (!passwordEncoder.matches(changePasswordDto.getOldPassword(), user.getPassword())) {
            throw new UnauthorizedException("Wrong password");
        }

        user.setPassword(passwordEncoder.encode(changePasswordDto.getNewPassword()));
        userRepository.save(user);
    }

}



