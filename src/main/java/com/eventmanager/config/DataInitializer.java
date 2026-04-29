package com.eventmanager.config;

import com.eventmanager.entity.User;
import com.eventmanager.enums.Role;
import com.eventmanager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@eventmanager.com")) {
                User admin = User.builder()
                        .name("System Admin")
                        .email("admin@eventmanager.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .build();
                userRepository.save(admin);
                System.out.println("✅ Created default admin: admin@eventmanager.com / admin123");
            }
        };
    }
}
