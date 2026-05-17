package org.example.config;

import org.example.models.Account;
import org.example.models.User;
import org.example.models.UserRole;
import org.example.repository.AccountRepository;
import org.example.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initSystemAccount(AccountRepository accountRepository,
                                        UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        return args -> {

            String systemEmail = "system@internal.app";
            User systemUser = userRepository.findByEmail(systemEmail)
                    .orElseGet(()->{
                        User user = new User();
                        user.setFirstName("System");
                        user.setLastName("Internal");
                        user.setEmail(systemEmail);
                        user.setPassword(passwordEncoder.encode("system"));
                        user.setActive(true);
                        user.setSystem(true);
                        user.setRole(UserRole.ROLE_SYSTEM);

                        return userRepository.save(user);
            });

            boolean exists = accountRepository.existsByAccountNumber("SYSTEM");

            if (!exists) {
                Account systemAccount = new Account();
                systemAccount.setAccountNumber("SYSTEM");
                systemAccount.setBalance(BigDecimal.ZERO);
                systemAccount.setActive(true);
                systemAccount.setUser(systemUser);

                accountRepository.save(systemAccount);
            }

            String adminEmail = "admin@internal.app";

            userRepository.findByEmail(adminEmail)
                    .orElseGet(() -> {

                        User admin = new User();
                        admin.setFirstName("Admin");
                        admin.setLastName("System");
                        admin.setEmail(adminEmail);

                        admin.setPassword(passwordEncoder.encode("admin123"));

                        admin.setActive(true);
                        admin.setRole(UserRole.ROLE_ADMIN);

                        return userRepository.save(admin);
                    });

        };


    }
    
}
