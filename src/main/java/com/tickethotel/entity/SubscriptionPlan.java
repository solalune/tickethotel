package com.tickethotel.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Plan d'abonnement : BASIC, PRO, ENTERPRISE
 * Les limites sont -1 quand elles sont illimitées
 */
@Entity
@Table(name = "subscription_plans")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;                   // BASIC, PRO, ENTERPRISE

    @Column(nullable = false)
    private Double price;                  // Prix mensuel en euros

    private int maxUsers;                  // -1 = illimité
    private int maxTechnicians;            // -1 = illimité
    private int maxTicketsPerMonth;        // -1 = illimité
    private boolean advancedReporting;     // Reporting avancé activé ?
}
