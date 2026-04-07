package com.tickethotel.service;

import com.tickethotel.dto.request.CreateUserRequest;
import com.tickethotel.dto.response.UserResponse;
import com.tickethotel.entity.Hotel;
import com.tickethotel.entity.User;
import com.tickethotel.exception.ApiException;
import com.tickethotel.mapper.EntityMapper;
import com.tickethotel.model.Role;
import com.tickethotel.repository.HotelRepository;
import com.tickethotel.repository.UserRepository;
import com.tickethotel.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final HotelRepository hotelRepo;
    private final PasswordEncoder passwordEncoder;
    private final SubscriptionGuard subscriptionGuard;
    private final EntityMapper mapper;

    public UserResponse createUser(Long hotelId, CreateUserRequest req, UserPrincipal creator) {
        // Sécurité : l'admin ne peut créer des users que dans son propre hôtel
        if (!hotelId.equals(creator.getHotelId())) {
            throw ApiException.forbidden("Vous ne pouvez pas créer des utilisateurs dans un autre hôtel.");
        }

        // On ne peut pas créer un SUPER_ADMIN via cette route
        if (req.getRole() == Role.SUPER_ADMIN) {
            throw ApiException.forbidden("Impossible de créer un SUPER_ADMIN via cette route.");
        }

        // Vérifie les limites selon le rôle
        if (req.getRole() == Role.TECHNICIAN) {
            subscriptionGuard.checkCanAddTechnician(hotelId);
        } else {
            subscriptionGuard.checkCanAddUser(hotelId);
        }

        // Vérifie l'unicité de l'email
        if (userRepo.existsByEmail(req.getEmail())) {
            throw ApiException.conflict("Un compte avec cet email existe déjà.");
        }

        Hotel hotel = hotelRepo.findById(hotelId)
                .orElseThrow(() -> ApiException.notFound("Hôtel introuvable"));

        User user = User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(req.getRole())
                .hotel(hotel)
                .active(true)
                .build();

        userRepo.save(user);
        return mapper.toUserResponse(user);
    }

    public List<UserResponse> getHotelUsers(Long hotelId, UserPrincipal caller) {
        // Vérifie l'accès au bon hôtel
        if (!hotelId.equals(caller.getHotelId())) {
            throw ApiException.forbidden("Accès refusé.");
        }
        return userRepo.findByHotelId(hotelId).stream()
                .map(mapper::toUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse toggleUserActive(Long hotelId, Long userId, UserPrincipal caller) {
        if (!hotelId.equals(caller.getHotelId())) {
            throw ApiException.forbidden("Accès refusé.");
        }

        User user = userRepo.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));

        // Vérifie que l'utilisateur appartient bien à cet hôtel
        if (user.getHotel() == null || !user.getHotel().getId().equals(hotelId)) {
            throw ApiException.forbidden("Cet utilisateur n'appartient pas à votre hôtel.");
        }

        // Bascule actif/inactif
        user.setActive(!user.isActive());
        userRepo.save(user);
        return mapper.toUserResponse(user);
    }
}
