package com.tickethotel.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

/**
 * Exception générique pour toutes les erreurs métier.
 * On l'utilise partout à la place des exceptions Java standard.
 */
@Getter
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    // Raccourcis pratiques
    public static ApiException notFound(String message) {
        return new ApiException(message, HttpStatus.NOT_FOUND);
    }

    public static ApiException forbidden(String message) {
        return new ApiException(message, HttpStatus.FORBIDDEN);
    }

    public static ApiException conflict(String message) {
        return new ApiException(message, HttpStatus.CONFLICT);
    }

    public static ApiException badRequest(String message) {
        return new ApiException(message, HttpStatus.BAD_REQUEST);
    }

    public static ApiException subscriptionExpired() {
        return new ApiException("Abonnement expiré. Veuillez renouveler votre abonnement.", HttpStatus.PAYMENT_REQUIRED);
    }

    public static ApiException subscriptionSuspended() {
        return new ApiException("Compte suspendu. Contactez le support.", HttpStatus.FORBIDDEN);
    }
}
