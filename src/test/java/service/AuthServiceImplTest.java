package service;

import org.example.dto.authDto.AuthToken;
import org.example.dto.authDto.LoginDto;
import org.example.dto.userDto.CreateUserDto;
import org.example.exception.ConflictException;
import org.example.exception.ResourceNotFoundException;
import org.example.models.User;
import org.example.models.UserRole;
import org.example.repository.UserRepository;
import org.example.service.impl.AuthServiceImpl;
import org.example.service.impl.JWTService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_ShouldCreateUserAndReturnToken() {

        CreateUserDto dto = new CreateUserDto();
        dto.setEmail("test@mail.com");
        dto.setPassword("1234");

        when(userRepository.findByEmail(dto.getEmail()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("1234"))
                .thenReturn("encodedPassword");

        when(jwtService.generateToken(any(User.class)))
                .thenReturn("jwt-token");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuthToken result = authService.register(dto);

        assertEquals("jwt-token", result.getToken());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals(BigDecimal.ZERO, savedUser.getTurnover());
        assertEquals(UserRole.ROLE_USER, savedUser.getRole());

        verify(jwtService).generateToken(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenUserAlreadyExists() {

        CreateUserDto dto = new CreateUserDto();
        dto.setEmail("test@mail.com");

        when(userRepository.findByEmail(dto.getEmail()))
                .thenReturn(Optional.of(new User()));

        ConflictException ex = assertThrows(
                ConflictException.class,
                () -> authService.register(dto)
        );

        assertEquals("User already exists", ex.getMessage());

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_ShouldReturnToken() {

        LoginDto dto = new LoginDto();
        dto.setEmail("test@mail.com");
        dto.setPassword("1234");

        User user = new User();
        user.setEmail("test@mail.com");

        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any()))
                .thenReturn(auth);

        when(auth.getName())
                .thenReturn("test@mail.com");

        when(userRepository.findByEmail("test@mail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(user))
                .thenReturn("jwt-token");

        AuthToken result = authService.login(dto);

        assertEquals("jwt-token", result.getToken());

        verify(authenticationManager).authenticate(any());
        verify(jwtService).generateToken(user);
    }

    @Test
    void login_ShouldThrowException_WhenUserNotFound() {

        LoginDto dto = new LoginDto();
        dto.setEmail("test@mail.com");

        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any()))
                .thenReturn(auth);

        when(auth.getName())
                .thenReturn("test@mail.com");

        when(userRepository.findByEmail("test@mail.com"))
                .thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> authService.login(dto)
        );

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void logout_ShouldReturnString() {

        String result = authService.logout();

        assertEquals("logout", result);
    }
}
