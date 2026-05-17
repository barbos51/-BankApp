package service;

import org.example.dto.userDto.CreateUserByAdminDto;
import org.example.dto.userDto.UserDto;
import org.example.exception.AccessDeniedException;
import org.example.exception.BadRequestException;
import org.example.exception.ConflictException;
import org.example.exception.ResourceNotFoundException;
import org.example.models.User;
import org.example.models.UserPrincipal;
import org.example.models.UserRole;
import org.example.repository.UserRepository;
import org.example.service.impl.AdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminServiceImpl adminService;

    private CreateUserByAdminDto createUserDto;
    private UserPrincipal userPrincipal;

    @BeforeEach
    void setUp() {
        createUserDto = new CreateUserByAdminDto();
        createUserDto.setFirstName("John");
        createUserDto.setLastName("Doe");
        createUserDto.setEmail("john@example.com");
        createUserDto.setPhoneNumber("123456789");
        createUserDto.setPassword("password");
        createUserDto.setRole(UserRole.ROLE_USER);

        User admin = new User();
        admin.setId(1L);
        admin.setRole(UserRole.ROLE_ADMIN);

        userPrincipal = new UserPrincipal(admin);
    }

    @Test
    void getUserById_ShouldReturnUserDto() {
        User user = new User();
        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("example@example.com");
        user.setSystem(false);
        user.setRole(UserRole.ROLE_USER);


        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserDto result = adminService.getUserById(1L);

        assertNotNull(result);
        assertEquals(user.getFirstName(), result.getFirstName());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> adminService.getUserById(1L)
        );

        assertEquals("User does not exist", exception.getMessage());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_ShouldThrowException_WhenUserIsSystem() {
        User user = new User();
        user.setId(1L);
        user.setSystem(true);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> adminService.getUserById(1L)
        );

        assertEquals("Access denied", exception.getMessage());

        verify(userRepository).findById(1L);
    }

    @Test
    void createUser_ShouldCreateUserSuccessfully() {
        when(userRepository.findByEmail(createUserDto.getEmail()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(createUserDto.getPassword()))
                .thenReturn("encodedPassword");

        UserDto result = adminService.createUser(createUserDto, userPrincipal);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals("John", savedUser.getFirstName());
        assertEquals("Doe", savedUser.getLastName());
        assertEquals("john@example.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals(UserRole.ROLE_USER, savedUser.getRole());

        assertNotNull(result);
    }

    @Test
    void createUser_ShouldThrowException_WhenUserAlreadyExists() {
        when(userRepository.findByEmail(createUserDto.getEmail()))
                .thenReturn(Optional.of(new User()));

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> adminService.createUser(createUserDto, userPrincipal)
        );

        assertEquals("User already exists", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenRoleIsSystem() {
        createUserDto.setRole(UserRole.ROLE_SYSTEM);

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> adminService.createUser(createUserDto, userPrincipal)
        );

        assertEquals("Access denied", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changeUserRole_ShouldChangeRoleSuccessfully() {
        User user = new User();
        user.setId(2L);
        user.setRole(UserRole.ROLE_USER);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(user));

        UserDto result = adminService.changeUserRole(
                2L,
                UserRole.ROLE_ADMIN,
                userPrincipal
        );

        assertEquals(UserRole.ROLE_ADMIN, user.getRole());

        verify(userRepository).save(user);

        assertNotNull(result);
    }

    @Test
    void changeUserRole_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> adminService.changeUserRole(
                        1L,
                        UserRole.ROLE_ADMIN,
                        userPrincipal
                )
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void changeUserRole_ShouldThrowException_WhenAdminChangesOwnRole() {
        User sameAdmin = new User();
        sameAdmin.setId(1L);
        sameAdmin.setRole(UserRole.ROLE_ADMIN);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(sameAdmin));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> adminService.changeUserRole(
                        1L,
                        UserRole.ROLE_USER,
                        userPrincipal
                )
        );

        assertEquals("Cannot change your own role", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changeUserRole_ShouldThrowException_WhenUserIsSystem() {
        User systemUser = new User();
        systemUser.setId(2L);
        systemUser.setRole(UserRole.ROLE_SYSTEM);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(systemUser));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> adminService.changeUserRole(
                        2L,
                        UserRole.ROLE_USER,
                        userPrincipal
                )
        );

        assertEquals("Access denied", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changeUserRole_ShouldThrowException_WhenAssigningSystemRole() {
        User user = new User();
        user.setId(2L);
        user.setRole(UserRole.ROLE_USER);

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(user));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> adminService.changeUserRole(
                        2L,
                        UserRole.ROLE_SYSTEM,
                        userPrincipal
                )
        );

        assertEquals("Access denied", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }
}