package com.guvi.projects.StockFlow.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.guvi.projects.StockFlow.controller.AuthController;
import com.guvi.projects.StockFlow.controller.TestController;

import com.guvi.projects.StockFlow.dto.AuthRequest;
import com.guvi.projects.StockFlow.dto.AuthResponse;

import com.guvi.projects.StockFlow.security.CustomUserDetailsService;
import com.guvi.projects.StockFlow.security.JwtUtil;

import com.guvi.projects.StockFlow.service.AuthService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.context.annotation.Import;

import org.springframework.http.MediaType;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({
        AuthController.class,
        TestController.class
})
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private AuthService authService;

    @Test
    void shouldAllowAuthEndpoints() throws Exception {

        AuthRequest request = new AuthRequest(
                "test@gmail.com",
                "password"
        );

        when(authService.login(any(AuthRequest.class)))
                .thenReturn(new AuthResponse("token"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldBlockProtectedEndpointsWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/api/protected"))
                .andExpect(status().isForbidden());
    }

    @Test
    void passwordEncoderShouldWorkCorrectly() {

        String rawPassword = "password123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertThat(passwordEncoder.matches(rawPassword, encodedPassword))
                .isTrue();
    }
}