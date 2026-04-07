package com.tickethotel.config;

import com.tickethotel.entity.User;
import com.tickethotel.model.Role;
import com.tickethotel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * S'exécute une seule fois au premier démarrage.
 * Crée le compte SUPER_ADMIN s'il n'existe pas déjà.
 *
 * Identifiants par défaut (À CHANGER EN PRODUCTION) :
 *   Email    : superadmin@tickethotel.com
 *   Password : Admin1234!
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String superAdminEmail = "superadmin@tickethotel.com";

        if (!userRepo.existsByEmail(superAdminEmail)) {
            User superAdmin = User.builder()
                    .firstName("Super")
                    .lastName("Admin")
                    .email(superAdminEmail)
                    .password(passwordEncoder.encode("Admin1234!"))
                    .role(Role.SUPER_ADMIN)
                    .hotel(null)   // Le SUPER_ADMIN n'appartient à aucun hôtel
                    .active(true)
                    .build();

            userRepo.save(superAdmin);
            log.info("✅ SUPER_ADMIN créé : {} / Admin1234! — CHANGEZ CE MOT DE PASSE !", superAdminEmail);
        } else {
            log.info("ℹ️  SUPER_ADMIN déjà présent, aucune action.");
        }
    }
}
