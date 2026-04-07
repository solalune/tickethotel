package com.tickethotel.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Intercepte toutes les exceptions et retourne une réponse JSON propre.
 * Sans ça, Spring retournerait du HTML ou une réponse illisible.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Nos erreurs métier personnalisées
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> handleApiException(ApiException ex) {
        return ResponseEntity.status(ex.getStatus()).body(buildError(ex.getMessage(), ex.getStatus().value()));
    }

    // Erreurs de validation (@NotBlank, @Email, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst().orElse("Données invalides");
        return ResponseEntity.badRequest().body(buildError(message, 400));
    }

    // Erreur générique inattendue
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        return ResponseEntity.internalServerError().body(buildError("Erreur serveur interne", 500));
    }

    private Map<String, Object> buildError(String message, int status) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now().toString());
        error.put("status", status);
        error.put("error", message);
        return error;
    }
}
