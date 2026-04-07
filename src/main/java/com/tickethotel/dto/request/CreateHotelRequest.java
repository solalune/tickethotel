package com.tickethotel.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateHotelRequest {
    @NotBlank(message = "Nom de l'hôtel obligatoire")
    private String name;

    @Email @NotBlank
    private String email;

    private String phone;
    private String address;

    @NotNull(message = "Plan d'abonnement obligatoire")
    private Long planId;  // ID du plan : 1=BASIC, 2=PRO, 3=ENTERPRISE
}
