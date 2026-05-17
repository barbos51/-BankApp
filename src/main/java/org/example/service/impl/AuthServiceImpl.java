package org.example.service.impl;

import org.example.dto.authDto.AuthToken;
import org.example.dto.authDto.LoginDto;
import org.example.dto.userDto.CreateUserDto;
import org.example.mapper.UserMapper;
import org.example.models.User;
import org.example.repository.UserRepository;
import org.example.exception.ConflictException;
import org.example.exception.ResourceNotFoundException;
import org.example.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    public  AuthServiceImpl(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JWTService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public AuthToken register(CreateUserDto createUserDto) {
        if(userRepository.findByEmail(createUserDto.getEmail()).isPresent()){
            throw new ConflictException("User already exists");
        }
        User user = UserMapper.mapToUser(createUserDto);
        user.setPassword(passwordEncoder.encode(createUserDto.getPassword()));
        userRepository.save(user);

        String token = jwtService.generateToken(user);

        return new AuthToken(token);
    }

    @Override
    public AuthToken login(LoginDto loginDto) {

        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getEmail(),
                        loginDto.getPassword()
                )
        );

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtService.generateToken(user);

        return new AuthToken(token);
    }

    @Override
    public String logout() {
        return "logout";
    }
}
