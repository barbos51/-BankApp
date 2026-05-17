package service;

import org.example.dto.userDto.UpdateUserDto;
import org.example.dto.userDto.UserDto;
import org.example.exception.AccessDeniedException;
import org.example.models.User;
import org.example.models.UserRole;
import org.example.repository.UserRepository;
import org.example.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();

        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setSystem(false);
        user.setActive(true);
        user.setRole(UserRole.ROLE_USER);
    }

    @Test
    void getAllUsers_ShouldReturnUsersList() {

        List<User> users = List.of(user);

        when(userRepository.findAllByIsSystemFalse())
                .thenReturn(users);

        List<UserDto> result = userService.getAllUsers();

        assertEquals(1, result.size());

        verify(userRepository).findAllByIsSystemFalse();
    }

    @Test
    void updateUser_ShouldUpdateUser() {

        UpdateUserDto updateUserDto = new UpdateUserDto();
        updateUserDto.setFirstName("UpdatedName");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        UserDto result = userService.updateUser(1L, updateUserDto);

        assertNotNull(result);

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserIsSystem() {

        user.setSystem(true);

        UpdateUserDto updateUserDto = new UpdateUserDto();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> userService.updateUser(1L, updateUserDto)
        );

        assertEquals("Access denied", exception.getMessage());

        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any());
    }

    @Test
    void closeUser_ShouldDeactivateUser() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userService.closeUser(1L);

        assertFalse(user.isActive());

        verify(userRepository).save(user);
    }

    @Test
    void closeUser_ShouldThrowException_WhenUserIsSystem() {

        user.setSystem(true);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> userService.closeUser(1L)
        );

        assertEquals("Access denied", exception.getMessage());

        verify(userRepository, never()).save(any());
    }
}
