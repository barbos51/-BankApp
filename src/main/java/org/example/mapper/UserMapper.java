package org.example.mapper;

import org.example.dto.userDto.CreateUserDto;
import org.example.dto.userDto.UpdateUserDto;
import org.example.dto.userDto.UserDto;
import org.example.models.User;
import org.example.models.UserRole;

public class UserMapper {
    public static User mapToUser(CreateUserDto createUserDto)
    {
        User user = new User();
        user.setFirstName(createUserDto.getFirstName());
        user.setLastName(createUserDto.getLastName());
        user.setPhoneNumber(createUserDto.getPhoneNumber());
        user.setEmail(createUserDto.getEmail());
        user.setActive(true);
        user.setSystem(false);
        user.setRole(UserRole.ROLE_USER);
        return user;
    }
    public  static UserDto mapToUserDto(User user)
    {
        UserDto userDto = new UserDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getEmail(),
                user.getRole().name(),
                user.getTurnover() != null ? user.getTurnover().toString() : "0"
        );
        return userDto;
    }

    public static void mapToUpdateUserDto(UpdateUserDto updateUserDto, User user) {
        if (updateUserDto.getFirstName() != null) {
            user.setFirstName(updateUserDto.getFirstName());
        }
        if (updateUserDto.getLastName() != null) {
            user.setLastName(updateUserDto.getLastName());
        }
        if (updateUserDto.getPhoneNumber() != null) {
            user.setPhoneNumber(updateUserDto.getPhoneNumber());
        }
        if (updateUserDto.getEmail() != null) {
            user.setEmail(updateUserDto.getEmail());
        }
    }


}
