package com.tickethotel.controller;

import com.tickethotel.dto.response.ReportResponse;
import com.tickethotel.security.UserPrincipal;
import com.tickethotel.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@Tag(name = "Reporting", description = "Statistiques et rapports (HOTEL_ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    @PreAuthorize("hasRole('HOTEL_ADMIN')")
    @Operation(summary = "Résumé des statistiques (tous plans actifs)")
    public ResponseEntity<ReportResponse> getSummary(@AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(reportService.getSummary(caller));
    }

    @GetMapping("/tickets")
    @PreAuthorize("hasRole('HOTEL_ADMIN')")
    @Operation(summary = "Rapport détaillé (ENTERPRISE uniquement)")
    public ResponseEntity<ReportResponse> getAdvancedReport(@AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(reportService.getAdvancedReport(caller));
    }
}
