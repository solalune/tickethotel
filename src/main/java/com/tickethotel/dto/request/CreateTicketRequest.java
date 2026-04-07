package com.tickethotel.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateTicketRequest {
    @NotBlank(message = "Titre obligatoire")
    private String title;

    private String description;
}
