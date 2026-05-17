package org.example.service.impl;

import org.example.dto.userDto.CreateUserByAdminDto;
import org.example.dto.userDto.UserDto;
import org.example.mapper.UserMapper;
import org.example.models.User;
import org.example.models.UserPrincipal;
import org.example.models.UserRole;
import org.example.repository.UserRepository;
import org.example.exception.AccessDeniedException;
import org.example.exception.BadRequestException;
import org.example.exception.ConflictException;
import org.example.exception.ResourceNotFoundException;
import org.example.service.AdminService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;

    public AdminServiceImpl(UserRepository userRepository,
                            BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDto getUserById(Long id) {
        User user = userRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist"));

        if (user.isSystem()){
            throw new AccessDeniedException("Access denied");
        }

        return UserMapper.mapToUserDto(user);
    }

    @Transactional
    @Override
    public UserDto createUser(CreateUserByAdminDto createUserByAdminDto, UserPrincipal userPrincipal) {
        if(createUserByAdminDto.getRole() == UserRole.ROLE_SYSTEM){
            throw new AccessDeniedException("Access denied");
        }

        boolean exists = userRepository.findByEmail(createUserByAdminDto.getEmail()).isPresent();

        if(exists){
            throw new ConflictException("User already exists");
        }



        User newUser = new User();
        newUser.setFirstName(createUserByAdminDto.getFirstName());
        newUser.setLastName(createUserByAdminDto.getLastName());
        newUser.setEmail(createUserByAdminDto.getEmail());
        newUser.setPhoneNumber(createUserByAdminDto.getPhoneNumber());
        newUser.setActive(true);
        newUser.setSystem(false);
        newUser.setRole(createUserByAdminDto.getRole());
        newUser.setPassword(passwordEncoder.encode(createUserByAdminDto.getPassword()));
        userRepository.save(newUser);

        return UserMapper.mapToUserDto(newUser);
    }

    @Transactional
    @Override
    public UserDto changeUserRole(Long id, UserRole userRole, UserPrincipal userPrincipal) {
        User admin = userPrincipal.getUser();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if(admin.getId().equals(user.getId())){
            throw new BadRequestException("Cannot change your own role");
        }

        if(user.getRole() == UserRole.ROLE_SYSTEM || userRole == UserRole.ROLE_SYSTEM){
            throw new AccessDeniedException("Access denied");
        }

        user.setRole(userRole);

        userRepository.save(user);
        return UserMapper.mapToUserDto(user);
    }
}
