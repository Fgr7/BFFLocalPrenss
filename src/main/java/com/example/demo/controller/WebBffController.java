package com.example.demo.controller;

import com.example.demo.dto.web.WebDashboardDto;
import com.example.demo.dto.web.WebDashboardDto.AnalyticsDto;
import com.example.demo.dto.web.WebProductCommentsDto;
import com.example.demo.dto.CommentDto;
import com.example.demo.service.bff.WebBffService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/web/v1")
@CrossOrigin(origins = "*")
public class WebBffController {

    private final WebBffService webBffService;

    public WebBffController(WebBffService webBffService) {
        this.webBffService = webBffService;
    }

    @GetMapping(value = "/dashboard/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<WebDashboardDto> getWebDashboard(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return webBffService.getWebDashboard(userId, page, size);
    }

    @GetMapping(value = "/dashboard/admin", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<WebDashboardDto> getAdminDashboard() {
        return webBffService.getAdminDashboard();
    }

    @GetMapping(value = "/products/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<com.example.demo.dto.ProductDto>> searchProducts(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return webBffService.searchProducts(query, page, size);
    }

    @GetMapping(value = "/products/category/{category}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<com.example.demo.dto.ProductDto>> getProductsByCategory(@PathVariable String category) {
        return webBffService.getProductsByCategory(category);
    }

    @GetMapping(value = "/analytics/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<AnalyticsDto> getUserAnalytics(@PathVariable String userId) {
        return webBffService.getUserAnalytics(userId);
    }

    /**
     * Obtiene todos los comentarios de un producto con información completa
     * Específico para cliente web con paginación y analíticas detalladas
     */
    @GetMapping(value = "/products/{productId}/comments", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<WebProductCommentsDto> getProductComments(
            @PathVariable String productId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        return webBffService.getProductComments(productId, page, size, sortBy);
    }

    /**
     * Obtiene comentarios filtrados por calificación para cliente web
     */
    @GetMapping(value = "/products/{productId}/comments/rating/{rating}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<CommentDto>> getCommentsByRating(
            @PathVariable String productId,
            @PathVariable Integer rating,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return webBffService.getCommentsByRating(productId, rating, page, size);
    }

    /**
     * Obtiene estadísticas detalladas de comentarios para administradores web
     */
    @GetMapping(value = "/products/{productId}/comments/analytics", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<WebBffService.CommentAnalyticsDto> getCommentAnalytics(@PathVariable String productId) {
        return webBffService.getCommentAnalytics(productId);
    }

    /**
     * Crea un nuevo comentario desde el cliente web
     */
    @PostMapping(value = "/comments", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<CommentDto> createComment(@RequestBody CommentDto commentDto) {
        return webBffService.createComment(commentDto);
    }

    /**
     * Actualiza un comentario existente desde el cliente web
     */
    @PutMapping(value = "/comments/{commentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<CommentDto> updateComment(@PathVariable String commentId, @RequestBody CommentDto commentDto) {
        return webBffService.updateComment(commentId, commentDto);
    }

    /**
     * Elimina un comentario desde el cliente web (función administrativa)
     */
    @DeleteMapping(value = "/comments/{commentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Void> deleteComment(@PathVariable String commentId) {
        return webBffService.deleteComment(commentId);
    }

    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<String> health() {
        return Mono.just("{\"status\":\"UP\",\"service\":\"web-bff\"}");
    }
}
