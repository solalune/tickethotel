package com.tickethotel.dto.request;

import com.tickethotel.model.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateTicketStatusRequest {
    @NotNull(message = "Statut obligatoire")
    private TicketStatus status;
}
