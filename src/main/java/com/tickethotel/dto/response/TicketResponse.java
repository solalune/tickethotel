package com.tickethotel.dto.response;

import com.tickethotel.model.TicketStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TicketResponse {
    private Long id;
    private String title;
    private String description;
    private TicketStatus status;
    private Long hotelId;
    private String hotelName;
    private UserResponse createdBy;
    private UserResponse assignedTo;  // peut être null
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private List<CommentResponse> comments;
}
