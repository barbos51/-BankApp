package org.example.dto.userDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.models.UserRole;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpgradeRoleDto {
    private UserRole userRole;
    private String accountNumber;

}
