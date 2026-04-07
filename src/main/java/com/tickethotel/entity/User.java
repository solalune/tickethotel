package com.tickethotel.entity;

import com.tickethotel.model.Role;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Utilisateur de l'application.
 * - Si role = SUPER_ADMIN, hotel est null
 * - Sinon, hotel est obligatoire (isolation multi-tenant)
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;   // Toujours hashé avec BCrypt

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Null uniquement pour SUPER_ADMIN
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Méthode utilitaire
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
