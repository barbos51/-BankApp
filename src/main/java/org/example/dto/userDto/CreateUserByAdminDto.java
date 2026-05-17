package org.example.dto.userDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.models.UserRole;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserByAdminDto {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private UserRole role;
}
