package com.tickethotel.service;

import com.tickethotel.dto.request.LoginRequest;
import com.tickethotel.dto.request.RegisterClientRequest;
import com.tickethotel.dto.response.AuthResponse;
import com.tickethotel.entity.Hotel;
import com.tickethotel.entity.User;
import com.tickethotel.exception.ApiException;
import com.tickethotel.model.Role;
import com.tickethotel.repository.HotelRepository;
import com.tickethotel.repository.UserRepository;
import com.tickethotel.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final HotelRepository hotelRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SubscriptionGuard subscriptionGuard;

    public AuthResponse login(LoginRequest req) {
        // 1. Trouve l'utilisateur par email
        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> ApiException.badRequest("Email ou mot de passe incorrect"));

        // 2. Vérifie que le compte est actif
        if (!user.isActive()) {
            throw ApiException.forbidden("Compte désactivé. Contactez votre administrateur.");
        }

        // 3. Vérifie le mot de passe (BCrypt compare le hash)
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw ApiException.badRequest("Email ou mot de passe incorrect");
        }

        // 4. Génère le token JWT
        Long hotelId = user.getHotel() != null ? user.getHotel().getId() : null;
        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole().name(), hotelId);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .hotelId(hotelId)
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();
    }

    public AuthResponse registerClient(RegisterClientRequest req) {
        // 1. Vérifie que l'email n'existe pas déjà
        if (userRepo.existsByEmail(req.getEmail())) {
            throw ApiException.conflict("Un compte avec cet email existe déjà.");
        }

        // 2. Vérifie que l'hôtel existe
        Hotel hotel = hotelRepo.findById(req.getHotelId())
                .orElseThrow(() -> ApiException.notFound("Hôtel introuvable (id=" + req.getHotelId() + ")"));

        // 3. Vérifie l'abonnement et les limites
        subscriptionGuard.checkCanAddUser(hotel.getId());

        // 4. Crée l'utilisateur
        User user = User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))  // TOUJOURS hasher !
                .role(Role.CLIENT)
                .hotel(hotel)
                .active(true)
                .build();

        userRepo.save(user);

        // 5. Génère le token
        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole().name(), hotel.getId());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .hotelId(hotel.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();
    }
}
