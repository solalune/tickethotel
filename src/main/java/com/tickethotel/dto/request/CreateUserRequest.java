package com.tickethotel.dto.request;

import com.tickethotel.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @Email @NotBlank private String email;
    @NotBlank private String password;

    @NotNull(message = "Rôle obligatoire")
    private Role role;   // HOTEL_ADMIN, TECHNICIAN, ou CLIENT
}
