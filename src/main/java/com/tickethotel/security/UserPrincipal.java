package com.tickethotel.security;

import com.tickethotel.model.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Représente l'utilisateur authentifié dans le contexte de sécurité.
 * Disponible dans tous les controllers via @AuthenticationPrincipal.
 */
@Getter
@AllArgsConstructor
public class UserPrincipal {
    private Long id;
    private String email;
    private Role role;
    private Long hotelId;  // null pour SUPER_ADMIN
}
