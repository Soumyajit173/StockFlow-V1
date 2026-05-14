package com.guvi.projects.StockFlow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.projects.StockFlow.dto.AuthRequest;
import com.guvi.projects.StockFlow.dto.AuthResponse;
import com.guvi.projects.StockFlow.entity.User;
import com.guvi.projects.StockFlow.enums.Role;
import com.guvi.projects.StockFlow.exception.BadRequestException;
import com.guvi.projects.StockFlow.exception.GlobalExceptionHandler;
import com.guvi.projects.StockFlow.exception.ResourceNotFoundException;
import com.guvi.projects.StockFlow.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Include GlobalExceptionHandler to handle exceptions thrown by controllers
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void register_ShouldReturnCreatedUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);

        when(authService.register(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void login_ShouldReturnAuthResponse() throws Exception {
        AuthRequest request = new AuthRequest("test@example.com","password123");

        AuthResponse response = new AuthResponse("jwt-token-123");

        when(authService.login(any(AuthRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-123"));
    }

    @Test
    void register_ShouldReturnBadRequestWhenServiceThrowsBadRequestException() throws Exception {
        User user = new User();
        user.setEmail("invalid");
        // Simulate service throwing BadRequestException (e.g., email already exists or validation fails)
        when(authService.register(any(User.class)))
                .thenThrow(new BadRequestException("User already exists with this email"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User already exists with this email"));
    }

    @Test
    void login_ShouldReturnUnauthorizedWhenInvalidCredentials() throws Exception {
        AuthRequest request = new AuthRequest("wrong@example.com", "wrong");


        // Simulate service throwing BadRequestException for invalid credentials
        // (Your AuthService might throw a specific exception – adjust accordingly)
        when(authService.login(any(AuthRequest.class)))
                .thenThrow(new BadRequestException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void register_ShouldReturnBadRequestForMissingFields() throws Exception {
        // Send an empty user object (missing all fields)
        User emptyUser = new User();

        // If your service expects non-null fields, it will likely throw a BadRequestException.
        // We simulate that.
        when(authService.register(any(User.class)))
                .thenThrow(new BadRequestException("Email and password are required"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyUser)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email and password are required"));
    }
}