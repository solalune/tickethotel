package com.tickethotel.repository;

import com.tickethotel.entity.HotelSubscription;
import com.tickethotel.model.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HotelSubscriptionRepository extends JpaRepository<HotelSubscription, Long> {
    // Récupère l'abonnement actif d'un hôtel
    Optional<HotelSubscription> findByHotelIdAndStatus(Long hotelId, SubscriptionStatus status);
}
