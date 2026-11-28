package com.gym.management.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gym.management.entity.Role;
import com.gym.management.service.UserService;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createInitialUsers(UserService userService) {
        return args -> {
            userService.createUserIfMissing(
                    "System Administrator",
                    "admin",
                    "Admin@123",
                    Role.ADMIN);

            userService.createUserIfMissing(
                    "Gym Receptionist",
                    "reception",
                    "Reception@123",
                    Role.RECEPTIONIST);
        };
    }
}
