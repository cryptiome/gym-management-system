package com.gym.management.controller;

import java.util.Optional;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.gym.management.entity.User;
import com.gym.management.service.UserService;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserService userService;

    public GlobalModelAttributes(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("currentUserName")
    public String currentUserName(Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return "";
        }

        Optional<User> user = userService.findByUsername(authentication.getName());
        return user.map(User::getFullName).orElse(authentication.getName());
    }

    @ModelAttribute("currentUserRole")
    public String currentUserRole(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().isEmpty()) {
            return "";
        }

        return authentication.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
    }
}
