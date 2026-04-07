package com.tickethotel.service;

import com.tickethotel.dto.request.CreateHotelRequest;
import com.tickethotel.dto.response.HotelResponse;
import com.tickethotel.entity.Hotel;
import com.tickethotel.entity.HotelSubscription;
import com.tickethotel.entity.SubscriptionPlan;
import com.tickethotel.exception.ApiException;
import com.tickethotel.mapper.EntityMapper;
import com.tickethotel.model.SubscriptionStatus;
import com.tickethotel.repository.HotelRepository;
import com.tickethotel.repository.HotelSubscriptionRepository;
import com.tickethotel.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepo;
    private final HotelSubscriptionRepository subscriptionRepo;
    private final SubscriptionPlanRepository planRepo;
    private final EntityMapper mapper;

    @Transactional
    public HotelResponse createHotel(CreateHotelRequest req) {
        // 1. Vérifie l'unicité de l'email
        if (hotelRepo.existsByEmail(req.getEmail())) {
            throw ApiException.conflict("Un hôtel avec cet email existe déjà.");
        }

        // 2. Vérifie que le plan existe
        SubscriptionPlan plan = planRepo.findById(req.getPlanId())
                .orElseThrow(() -> ApiException.notFound("Plan introuvable (id=" + req.getPlanId() + ")"));

        // 3. Crée l'hôtel
        Hotel hotel = Hotel.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .address(req.getAddress())
                .active(true)
                .build();
        hotelRepo.save(hotel);

        // 4. Crée l'abonnement (1 mois par défaut, renouvelable)
        HotelSubscription subscription = HotelSubscription.builder()
                .hotel(hotel)
                .plan(plan)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(1))
                .build();
        subscriptionRepo.save(subscription);

        return mapper.toHotelResponse(hotel, subscription);
    }

    public List<HotelResponse> getAllHotels() {
        return hotelRepo.findAll().stream()
                .map(hotel -> {
                    HotelSubscription sub = subscriptionRepo
                            .findByHotelIdAndStatus(hotel.getId(), SubscriptionStatus.ACTIVE)
                            .orElse(null);
                    return mapper.toHotelResponse(hotel, sub);
                })
                .collect(Collectors.toList());
    }

    public HotelResponse getHotel(Long hotelId) {
        Hotel hotel = hotelRepo.findById(hotelId)
                .orElseThrow(() -> ApiException.notFound("Hôtel introuvable"));
        HotelSubscription sub = subscriptionRepo
                .findByHotelIdAndStatus(hotelId, SubscriptionStatus.ACTIVE)
                .orElse(null);
        return mapper.toHotelResponse(hotel, sub);
    }

    @Transactional
    public HotelResponse updateSubscription(Long subscriptionId, Long planId, SubscriptionStatus status) {
        HotelSubscription sub = subscriptionRepo.findById(subscriptionId)
                .orElseThrow(() -> ApiException.notFound("Abonnement introuvable"));

        if (planId != null) {
            SubscriptionPlan plan = planRepo.findById(planId)
                    .orElseThrow(() -> ApiException.notFound("Plan introuvable"));
            sub.setPlan(plan);
            // Renouvelle pour 1 mois depuis aujourd'hui
            sub.setEndDate(LocalDate.now().plusMonths(1));
        }

        if (status != null) {
            sub.setStatus(status);
        }

        subscriptionRepo.save(sub);
        return mapper.toHotelResponse(sub.getHotel(), sub);
    }
}
