package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.gym.management.controller.AuthController;
import com.gym.management.controller.GlobalModelAttributes;
import com.gym.management.security.SecurityConfig;
import com.gym.management.service.CustomUserDetailsService;

@WebMvcTest(
        controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = GlobalModelAttributes.class
        )
)
@EnableWebSecurity
@Import(SecurityConfig.class)
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @BeforeEach
    void setUpUsers() {
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("Admin@123"))
                .roles("ADMIN")
                .build();

        UserDetails receptionist = User.withUsername("reception")
                .password(passwordEncoder.encode("Reception@123"))
                .roles("RECEPTIONIST")
                .build();

        UserDetails disabledUser = User.withUsername("disabled")
                .password(passwordEncoder.encode("Password@123"))
                .roles("RECEPTIONIST")
                .disabled(true)
                .build();

        when(customUserDetailsService.loadUserByUsername("admin"))
                .thenReturn(admin);

        when(customUserDetailsService.loadUserByUsername("reception"))
                .thenReturn(receptionist);

        when(customUserDetailsService.loadUserByUsername("disabled"))
                .thenReturn(disabledUser);
    }

    @Test
    void validLoginRedirectsToHome() throws Exception {
        mockMvc.perform(post("/login")
                .with(csrf())
                .param("username", "admin")
                .param("password", "Admin@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));
    }

    @Test
    void wrongPasswordReturnsToLogin() throws Exception {
        mockMvc.perform(post("/login")
                .with(csrf())
                .param("username", "admin")
                .param("password", "wrong-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void disabledUserCannotLogin() throws Exception {
        mockMvc.perform(post("/login")
                .with(csrf())
                .param("username", "disabled")
                .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void receptionistCannotOpenAdminArea() throws Exception {
        MockHttpSession session = loginAndGetSession("reception", "Reception@123");

        MvcResult result = mockMvc.perform(get("/admin/area").session(session))
                .andReturn();

        int responseStatus = result.getResponse().getStatus();

        assertNotEquals(200, responseStatus);

        if (responseStatus == 302) {
            String redirect = result.getResponse().getRedirectedUrl();
            assertNotNull(redirect);
            assertNotEquals("/login", redirect);
        } else {
            assertEquals(403, responseStatus);
        }
    }

    @Test
    void adminCanOpenAdminArea() throws Exception {
        MockHttpSession session = loginAndGetSession("admin", "Admin@123");

        mockMvc.perform(get("/admin/area").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-area"));
    }

    private MockHttpSession loginAndGetSession(String username, String password) throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                .with(csrf())
                .param("username", username)
                .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"))
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) loginResult.getRequest().getSession(false);

        assertNotNull(session);

        return session;
    }
}
