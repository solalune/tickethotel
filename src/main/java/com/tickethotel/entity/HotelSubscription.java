package com.tickethotel.entity;

import com.tickethotel.model.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/**
 * L'abonnement actif d'un hôtel.
 * Un hôtel ne peut avoir qu'un seul abonnement actif à la fois.
 */
@Entity
@Table(name = "hotel_subscriptions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HotelSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;
}
