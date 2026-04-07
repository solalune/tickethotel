package com.tickethotel.service;

import com.tickethotel.dto.request.LoginRequest;
import com.tickethotel.dto.response.AuthResponse;
import com.tickethotel.entity.Hotel;
import com.tickethotel.entity.User;
import com.tickethotel.exception.ApiException;
import com.tickethotel.model.Role;
import com.tickethotel.repository.HotelRepository;
import com.tickethotel.repository.UserRepository;
import com.tickethotel.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de AuthService.
 *
 * @Mock        = simule un objet (retourne ce qu'on lui dit de retourner)
 * @InjectMocks = la classe testée, avec ses @Mock injectés automatiquement
 *
 * Pattern AAA :
 *   Arrange  → prépare les données et mocks
 *   Act      → appelle la méthode à tester
 *   Assert   → vérifie le résultat
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepo;
    @Mock private HotelRepository hotelRepo;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;
    @Mock private SubscriptionGuard subscriptionGuard;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private Hotel testHotel;

    @BeforeEach
    void setUp() {
        testHotel = Hotel.builder()
                .id(1L).name("Hôtel Test").email("hotel@test.com").active(true)
                .build();

        testUser = User.builder()
                .id(1L).email("user@test.com").password("$2a$10$hashedpassword")
                .firstName("Jean").lastName("Dupont")
                .role(Role.CLIENT).hotel(testHotel).active(true)
                .build();
    }

    @Test
    @DisplayName("Login réussi → retourne token + infos utilisateur")
    void login_validCredentials_returnsToken() {
        // Arrange
        LoginRequest req = new LoginRequest();
        req.setEmail("user@test.com");
        req.setPassword("monMotDePasse");

        when(userRepo.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("monMotDePasse", "$2a$10$hashedpassword")).thenReturn(true);
        when(jwtUtil.generateToken(any(), any(), any(), any())).thenReturn("mon.jwt.token");

        // Act
        AuthResponse response = authService.login(req);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mon.jwt.token");
        assertThat(response.getEmail()).isEqualTo("user@test.com");
        assertThat(response.getRole()).isEqualTo("CLIENT");
        assertThat(response.getHotelId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Login email inexistant → ApiException 400")
    void login_unknownEmail_throwsBadRequest() {
        LoginRequest req = new LoginRequest();
        req.setEmail("fantome@test.com");
        req.setPassword("peu importe");

        when(userRepo.findByEmail("fantome@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Email ou mot de passe incorrect");
    }

    @Test
    @DisplayName("Login mauvais mot de passe → ApiException 400")
    void login_wrongPassword_throwsBadRequest() {
        LoginRequest req = new LoginRequest();
        req.setEmail("user@test.com");
        req.setPassword("mauvaisMotDePasse");

        when(userRepo.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("mauvaisMotDePasse", "$2a$10$hashedpassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Email ou mot de passe incorrect");
    }

    @Test
    @DisplayName("Login compte désactivé → ApiException 403")
    void login_disabledUser_throwsForbidden() {
        testUser.setActive(false);

        LoginRequest req = new LoginRequest();
        req.setEmail("user@test.com");
        req.setPassword("monMotDePasse");

        when(userRepo.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Compte désactivé");
    }

    @Test
    @DisplayName("Login vérifie mot de passe avant le token (appels Mockito)")
    void login_verifyInteractions() {
        LoginRequest req = new LoginRequest();
        req.setEmail("user@test.com");
        req.setPassword("monMotDePasse");

        when(userRepo.findByEmail("user@test.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(any(), any())).thenReturn(true);
        when(jwtUtil.generateToken(any(), any(), any(), any())).thenReturn("token");

        authService.login(req);

        // Vérifie que generateToken a bien été appelé exactement 1 fois
        verify(jwtUtil, times(1)).generateToken(
                eq("user@test.com"), eq(1L), eq("CLIENT"), eq(1L)
        );
    }
}
