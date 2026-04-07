package com.tickethotel.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignTicketRequest {
    @NotNull(message = "ID du technicien obligatoire")
    private Long technicianId;
}
