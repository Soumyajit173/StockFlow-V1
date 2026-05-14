package com.guvi.projects.StockFlow.service.impl;

import com.guvi.projects.StockFlow.dto.AuthRequest;
import com.guvi.projects.StockFlow.dto.AuthResponse;
import com.guvi.projects.StockFlow.entity.User;
import com.guvi.projects.StockFlow.enums.Role;
import com.guvi.projects.StockFlow.exception.BadRequestException;
import com.guvi.projects.StockFlow.exception.ResourceNotFoundException;
import com.guvi.projects.StockFlow.repository.UserRepository;
import com.guvi.projects.StockFlow.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_ShouldEncodePasswordAndSaveUser() {
        String rawPassword = "secret123";
        String encodedPassword = "encodedSecret";
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword(rawPassword);
        user.setRole(Role.USER);

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail("test@example.com");
        savedUser.setPassword(encodedPassword);
        savedUser.setRole(Role.USER);

        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = authService.register(user);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(encodedPassword, result.getPassword());
        verify(passwordEncoder).encode(rawPassword);
        verify(userRepository).save(user);
    }

    @Test
    void login_ShouldReturnAuthResponse_WhenCredentialsAreValid() {
        String email = "user@example.com";
        String rawPassword = "secret123";
        String encodedPassword = "encodedSecret";
        String token = "jwt.token.123";

        AuthRequest request = new AuthRequest(email, rawPassword);
        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(true);
        when(jwtUtil.generateToken(email)).thenReturn(token);

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals(token, response.token());
        verify(userRepository).findByEmailIgnoreCase(email);
        verify(passwordEncoder).matches(rawPassword, encodedPassword);
        verify(jwtUtil).generateToken(email);
    }

    @Test
    void login_ShouldThrowResourceNotFoundException_WhenUserNotFound() {
        String email = "nonexistent@example.com";
        AuthRequest request = new AuthRequest(email, "anyPass");

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.login(request));
        verify(userRepository).findByEmailIgnoreCase(email);
        verifyNoInteractions(passwordEncoder, jwtUtil);
    }

    @Test
    void login_ShouldThrowBadRequestException_WhenPasswordMismatch() {
        String email = "user@example.com";
        String rawPassword = "wrongPass";
        String encodedPassword = "correctEncoded";

        AuthRequest request = new AuthRequest(email, rawPassword);
        User user = new User();
        user.setEmail(email);
        user.setPassword(encodedPassword);

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.login(request));
        verify(userRepository).findByEmailIgnoreCase(email);
        verify(passwordEncoder).matches(rawPassword, encodedPassword);
        verifyNoInteractions(jwtUtil);
    }
}