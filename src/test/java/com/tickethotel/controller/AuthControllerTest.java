package com.tickethotel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tickethotel.config.SecurityConfig;
import com.tickethotel.dto.request.LoginRequest;
import com.tickethotel.dto.response.AuthResponse;
import com.tickethotel.security.JwtAuthFilter;
import com.tickethotel.security.JwtUtil;
import com.tickethotel.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration de la couche HTTP (Controller).
 *
 * @WebMvcTest lance uniquement la couche web (pas la BDD, pas les services réels).
 * MockMvc simule des requêtes HTTP sans démarrer un vrai serveur.
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("POST /auth/login avec bonnes données → 200 + token JSON")
    void login_validRequest_returns200WithToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("user@test.com");
        req.setPassword("monMotDePasse");

        AuthResponse fakeResponse = AuthResponse.builder()
                .token("jwt.token.fake")
                .email("user@test.com")
                .role("CLIENT")
                .hotelId(1L)
                .build();

        when(authService.login(any())).thenReturn(fakeResponse);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt.token.fake"))
                .andExpect(jsonPath("$.role").value("CLIENT"))
                .andExpect(jsonPath("$.email").value("user@test.com"));
    }

    @Test
    @DisplayName("POST /auth/login avec email invalide → 400 Bad Request")
    void login_invalidEmail_returns400() throws Exception {
        // L'email n'est pas valide → la validation @Email rejette avant le service
        String invalidBody = """
                {
                  "email": "pas-un-email",
                  "password": "monMotDePasse"
                }
                """;

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/login sans body → 400 Bad Request")
    void login_emptyBody_returns400() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
