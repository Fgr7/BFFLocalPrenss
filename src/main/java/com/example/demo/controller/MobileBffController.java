package com.example.demo.controller;

import com.example.demo.dto.mobile.MobileDashboardDto;
import com.example.demo.dto.mobile.MobileDashboardDto.NotificationDto;
import com.example.demo.service.bff.MobileBffService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/mobile/v1")
@CrossOrigin(origins = "*")
public class MobileBffController {

    private final MobileBffService mobileBffService;

    public MobileBffController(MobileBffService mobileBffService) {
        this.mobileBffService = mobileBffService;
    }

    @GetMapping(value = "/dashboard/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MobileDashboardDto> getMobileDashboard(@PathVariable String userId) {
        return mobileBffService.getMobileDashboard(userId);
    }

    @GetMapping(value = "/dashboard/{userId}/simple", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MobileDashboardDto> getSimpleMobileDashboard(@PathVariable String userId) {
        return mobileBffService.getSimpleMobileDashboard(userId);
    }

    @GetMapping(value = "/recommendations/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<com.example.demo.dto.ProductDto>> getProductRecommendations(
            @PathVariable String userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        return mobileBffService.getProductRecommendations(userId, limit);
    }

    @GetMapping(value = "/notifications/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<NotificationDto>> getUserNotifications(@PathVariable String userId) {
        return mobileBffService.getUserNotifications(userId);
    }

    @PatchMapping(value = "/notifications/{notificationId}/read", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Void> markNotificationAsRead(@PathVariable String notificationId) {
        return mobileBffService.markNotificationAsRead(notificationId);
    }

    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<String> health() {
        return Mono.just("{\"status\":\"UP\",\"service\":\"mobile-bff\"}");
    }
}
