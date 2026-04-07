package com.tickethotel.dto.response;

import com.tickethotel.model.SubscriptionStatus;
import lombok.*;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SubscriptionResponse {
    private Long id;
    private String planName;
    private Double planPrice;
    private SubscriptionStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private int maxUsers;
    private int maxTechnicians;
    private int maxTicketsPerMonth;
    private boolean advancedReporting;
}
