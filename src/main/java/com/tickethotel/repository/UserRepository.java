package com.tickethotel.repository;

import com.tickethotel.entity.User;
import com.tickethotel.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByHotelId(Long hotelId);
    // Compte les techniciens actifs d'un hôtel (pour vérifier la limite du plan)
    long countByHotelIdAndRoleAndActiveTrue(Long hotelId, Role role);
    // Compte tous les utilisateurs actifs d'un hôtel
    long countByHotelIdAndActiveTrue(Long hotelId);
}
