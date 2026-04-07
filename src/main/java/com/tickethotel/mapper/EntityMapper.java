package com.tickethotel.mapper;

import com.tickethotel.dto.response.*;
import com.tickethotel.entity.*;
import org.springframework.stereotype.Component;
import java.util.Collections;

/**
 * Convertit les entités (objets base de données) en DTOs (objets réponse JSON).
 * On ne renvoie JAMAIS une entité directement en JSON (fuite de données, boucles infinies...).
 */
@Component
public class EntityMapper {

    public UserResponse toUserResponse(User user) {
        if (user == null) return null;
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .hotelId(user.getHotel() != null ? user.getHotel().getId() : null)
                .hotelName(user.getHotel() != null ? user.getHotel().getName() : null)
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public CommentResponse toCommentResponse(TicketComment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorId(comment.getAuthor().getId())
                .authorName(comment.getAuthor().getFullName())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    public TicketResponse toTicketResponse(Ticket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .hotelId(ticket.getHotel().getId())
                .hotelName(ticket.getHotel().getName())
                .createdBy(toUserResponse(ticket.getCreatedBy()))
                .assignedTo(toUserResponse(ticket.getAssignedTo()))
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .comments(Collections.emptyList()) // chargé séparément si besoin
                .build();
    }

    public SubscriptionResponse toSubscriptionResponse(HotelSubscription sub) {
        if (sub == null) return null;
        SubscriptionPlan plan = sub.getPlan();
        return SubscriptionResponse.builder()
                .id(sub.getId())
                .planName(plan.getName())
                .planPrice(plan.getPrice())
                .status(sub.getStatus())
                .startDate(sub.getStartDate())
                .endDate(sub.getEndDate())
                .maxUsers(plan.getMaxUsers())
                .maxTechnicians(plan.getMaxTechnicians())
                .maxTicketsPerMonth(plan.getMaxTicketsPerMonth())
                .advancedReporting(plan.isAdvancedReporting())
                .build();
    }

    public HotelResponse toHotelResponse(Hotel hotel, HotelSubscription subscription) {
        return HotelResponse.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .email(hotel.getEmail())
                .phone(hotel.getPhone())
                .address(hotel.getAddress())
                .active(hotel.isActive())
                .createdAt(hotel.getCreatedAt())
                .subscription(toSubscriptionResponse(subscription))
                .build();
    }
}
