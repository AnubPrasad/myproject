package org.example.Controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.dto.StorageAnalyticsResponse;
import org.example.entity.User;
import org.example.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/storage")
    public ResponseEntity<StorageAnalyticsResponse> getStorageAnalytics(
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(analyticsService.getStorageAnalytics(user));
    }
}