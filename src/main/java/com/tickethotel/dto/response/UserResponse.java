package com.tickethotel.dto.response;

import com.tickethotel.model.Role;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private Long hotelId;
    private String hotelName;
    private boolean active;
    private LocalDateTime createdAt;
}
