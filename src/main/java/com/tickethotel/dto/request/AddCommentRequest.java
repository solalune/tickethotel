package com.tickethotel.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddCommentRequest {
    @NotBlank(message = "Contenu du commentaire obligatoire")
    private String content;
}
