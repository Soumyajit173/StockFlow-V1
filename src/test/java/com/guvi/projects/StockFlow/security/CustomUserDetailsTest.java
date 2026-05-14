package com.guvi.projects.StockFlow.security;

import com.guvi.projects.StockFlow.entity.User;
import com.guvi.projects.StockFlow.enums.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomUserDetailsTest {

    @Test
    void getAuthorities_ShouldReturnRoleWithPrefix() {
        User user = new User();
        user.setRole(Role.USER);
        CustomUserDetails userDetails = new CustomUserDetails(user);

        assertEquals(1, userDetails.getAuthorities().size());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void getAuthorities_ShouldReturnAdminRole() {
        User user = new User();
        user.setRole(Role.ADMIN);
        CustomUserDetails userDetails = new CustomUserDetails(user);

        assertEquals(1, userDetails.getAuthorities().size());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void getPassword_ShouldReturnUserPassword() {
        User user = new User();
        user.setPassword("encodedPassword123");
        CustomUserDetails userDetails = new CustomUserDetails(user);

        assertEquals("encodedPassword123", userDetails.getPassword());
    }

    @Test
    void getUsername_ShouldReturnUserEmail() {
        User user = new User();
        user.setEmail("test@example.com");
        CustomUserDetails userDetails = new CustomUserDetails(user);

        assertEquals("test@example.com", userDetails.getUsername());
    }

    @Test
    void accountStatusMethods_ShouldReturnTrue() {
        User user = new User();
        CustomUserDetails userDetails = new CustomUserDetails(user);

        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
        assertTrue(userDetails.isEnabled());
    }
}