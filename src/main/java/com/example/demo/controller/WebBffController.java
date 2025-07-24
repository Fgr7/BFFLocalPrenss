package com.example.demo.controller;

import com.example.demo.dto.web.WebDashboardDto;
import com.example.demo.dto.web.WebDashboardDto.AnalyticsDto;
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

    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<String> health() {
        return Mono.just("{\"status\":\"UP\",\"service\":\"web-bff\"}");
    }
}
