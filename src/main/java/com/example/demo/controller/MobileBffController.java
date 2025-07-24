package com.example.demo.controller;

import com.example.demo.dto.mobile.MobileDashboardDto;
import com.example.demo.dto.mobile.MobileDashboardDto.NotificationDto;
import com.example.demo.dto.mobile.MobileHighlightedCommentDto;
import com.example.demo.dto.CommentDto;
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

    /**
     * Obtiene el comentario más destacado de un producto específico
     * Optimizado para cliente móvil
     */
    @GetMapping(value = "/products/{productId}/highlighted-comment", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<MobileHighlightedCommentDto> getHighlightedComment(@PathVariable String productId) {
        return mobileBffService.getHighlightedComment(productId);
    }

    /**
     * Obtiene comentarios destacados de productos recomendados
     * Específico para cliente móvil
     */
    @GetMapping(value = "/users/{userId}/recommended-comments", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<MobileHighlightedCommentDto>> getHighlightedCommentsForRecommendedProducts(
            @PathVariable String userId,
            @RequestParam(defaultValue = "5") Integer limit) {
        return mobileBffService.getHighlightedCommentsForRecommendedProducts(userId, limit);
    }

    /**
     * Crea un nuevo comentario desde el cliente móvil
     */
    @PostMapping(value = "/comments", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<CommentDto> createComment(@RequestBody CommentDto commentDto) {
        return mobileBffService.createComment(commentDto);
    }

    /**
     * Da like a un comentario desde el cliente móvil
     */
    @PatchMapping(value = "/comments/{commentId}/like", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<CommentDto> likeComment(@PathVariable String commentId) {
        return mobileBffService.likeComment(commentId);
    }

    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<String> health() {
        return Mono.just("{\"status\":\"UP\",\"service\":\"mobile-bff\"}");
    }
}
