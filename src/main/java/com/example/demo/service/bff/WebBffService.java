package com.example.demo.service.bff;

import com.example.demo.dto.web.WebDashboardDto;
import com.example.demo.dto.web.WebDashboardDto.AnalyticsDto;
import com.example.demo.dto.web.WebDashboardDto.PaginationDto;
import com.example.demo.service.UserService;
import com.example.demo.service.OrderService;
import com.example.demo.service.ProductService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WebBffService {

    private final UserService userService;
    private final OrderService orderService;
    private final ProductService productService;

    public WebBffService(UserService userService, 
                        OrderService orderService,
                        ProductService productService) {
        this.userService = userService;
        this.orderService = orderService;
        this.productService = productService;
    }

    public Mono<WebDashboardDto> getWebDashboard(String userId, Integer page, Integer size) {
        // Combinar datos de múltiples microservicios para la interfaz web
        Mono<com.example.demo.dto.UserDto> userMono = userService.getUserById(userId);
        
        Mono<List<com.example.demo.dto.OrderDto>> orderHistoryMono = orderService
                .getOrdersByUserId(userId)
                .skip((long) (page != null ? page : 0) * (size != null ? size : 20))
                .take(size != null ? size : 20)
                .collectList();
        
        Mono<List<com.example.demo.dto.ProductDto>> productCatalogMono = productService
                .getAllProducts()
                .take(50) // Limitamos para evitar sobrecarga
                .collectList();
        
        Mono<AnalyticsDto> analyticsMono = buildAnalytics(userId);
        
        Mono<PaginationDto> paginationMono = buildPagination(userId, page, size);

        // Combinar todos los datos de forma paralela
        return Mono.zip(userMono, orderHistoryMono, productCatalogMono, analyticsMono, paginationMono)
                .map(tuple -> new WebDashboardDto(
                        tuple.getT1(),  // user
                        tuple.getT2(),  // orderHistory
                        tuple.getT3(),  // productCatalog
                        tuple.getT4(),  // analytics
                        tuple.getT5()   // pagination
                ));
    }

    public Mono<List<com.example.demo.dto.ProductDto>> searchProducts(String query, Integer page, Integer size) {
        return productService.searchProducts(query, page, size)
                .collectList();
    }

    public Mono<List<com.example.demo.dto.ProductDto>> getProductsByCategory(String category) {
        return productService.getProductsByCategory(category)
                .collectList();
    }

    public Mono<AnalyticsDto> getUserAnalytics(String userId) {
        return buildAnalytics(userId);
    }

    private Mono<AnalyticsDto> buildAnalytics(String userId) {
        Mono<Long> totalOrdersMono = orderService.countOrdersByUserId(userId);
        Mono<Double> totalSpentMono = orderService.getTotalSpentByUserId(userId);
        
        // Simulamos estadísticas de categorías (en un caso real vendría de un microservicio de analytics)
        Mono<Map<String, Integer>> categoriesStatsMono = Mono.just(createMockCategoriesStats());

        return Mono.zip(totalOrdersMono, totalSpentMono, categoriesStatsMono)
                .map(tuple -> new AnalyticsDto(
                        tuple.getT1(),  // totalOrders
                        tuple.getT2(),  // totalSpent
                        tuple.getT3()   // categoriesStats
                ));
    }

    private Mono<PaginationDto> buildPagination(String userId, Integer page, Integer size) {
        return orderService.countOrdersByUserId(userId)
                .map(totalElements -> {
                    int pageSize = size != null ? size : 20;
                    int currentPage = page != null ? page : 0;
                    int totalPages = (int) Math.ceil((double) totalElements / pageSize);
                    
                    return new PaginationDto(currentPage, totalPages, pageSize, totalElements);
                });
    }

    private Map<String, Integer> createMockCategoriesStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("Electronics", 15);
        stats.put("Clothing", 8);
        stats.put("Books", 12);
        stats.put("Home", 5);
        stats.put("Sports", 3);
        return stats;
    }

    public Mono<WebDashboardDto> getAdminDashboard() {
        // Dashboard específico para administradores web
        Mono<List<com.example.demo.dto.UserDto>> allUsersMono = userService.getAllUsers()
                .take(100)
                .collectList();
        
        Mono<List<com.example.demo.dto.ProductDto>> allProductsMono = productService.getAllProducts()
                .take(100)
                .collectList();

        return Mono.zip(allUsersMono, allProductsMono)
                .map(tuple -> {
                    // Convertimos usuarios a UserDto simulado para el admin
                    com.example.demo.dto.UserDto adminUser = new com.example.demo.dto.UserDto(
                            "admin", "admin", "admin@company.com", "Admin", "User", "/admin-avatar.png"
                    );
                    
                    AnalyticsDto globalAnalytics = new AnalyticsDto(
                            (long) tuple.getT1().size(),
                            tuple.getT2().stream().mapToDouble(p -> p.getPrice() != null ? p.getPrice() : 0.0).sum(),
                            createMockCategoriesStats()
                    );
                    
                    PaginationDto pagination = new PaginationDto(0, 1, 100, (long) tuple.getT2().size());
                    
                    return new WebDashboardDto(
                            adminUser,
                            List.of(), // Sin órdenes en vista admin
                            tuple.getT2(),
                            globalAnalytics,
                            pagination
                    );
                });
    }
}
