package com.example.demo.service.bff;

import com.example.demo.dto.web.WebDashboardDto;
import com.example.demo.dto.web.WebDashboardDto.AnalyticsDto;
import com.example.demo.dto.web.WebDashboardDto.PaginationDto;
import com.example.demo.dto.web.WebProductCommentsDto;
import com.example.demo.dto.web.WebProductCommentsDto.RatingDistributionDto;
import com.example.demo.dto.web.WebProductCommentsDto.CommentPaginationDto;
import com.example.demo.dto.CommentDto;
import com.example.demo.service.UserService;
import com.example.demo.service.OrderService;
import com.example.demo.service.ProductService;
import com.example.demo.service.CommentService;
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
    private final CommentService commentService;

    public WebBffService(UserService userService, 
                        OrderService orderService,
                        ProductService productService,
                        CommentService commentService) {
        this.userService = userService;
        this.orderService = orderService;
        this.productService = productService;
        this.commentService = commentService;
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

    /**
     * Obtiene todos los comentarios de un producto con información completa
     * Específico para cliente web con paginación y analíticas detalladas
     */
    public Mono<WebProductCommentsDto> getProductComments(String productId, Integer page, Integer size, String sortBy) {
        // Combinar información del producto con comentarios y estadísticas
        Mono<com.example.demo.dto.ProductDto> productMono = productService.getProductById(productId);
        
        Mono<List<CommentDto>> commentsMono = commentService
                .getAllCommentsByProductId(productId, page, size, sortBy)
                .collectList();
        
        Mono<Long> totalCommentsMono = commentService.getCommentCountByProductId(productId);
        
        Mono<Double> averageRatingMono = commentService.getAverageRatingByProductId(productId);
        
        Mono<CommentService.RatingDistribution> ratingDistMono = commentService
                .getRatingDistributionByProductId(productId);

        // Combinar todos los datos de forma paralela
        return Mono.zip(productMono, commentsMono, totalCommentsMono, averageRatingMono, ratingDistMono)
                .map(tuple -> {
                    com.example.demo.dto.ProductDto product = tuple.getT1();
                    List<CommentDto> comments = tuple.getT2();
                    Long totalComments = tuple.getT3();
                    Double averageRating = tuple.getT4();
                    CommentService.RatingDistribution ratingDist = tuple.getT5();
                    
                    // Crear distribución de calificaciones para el DTO
                    RatingDistributionDto ratingDistributionDto = new RatingDistributionDto(
                            ratingDist.getFiveStars(),
                            ratingDist.getFourStars(),
                            ratingDist.getThreeStars(),
                            ratingDist.getTwoStars(),
                            ratingDist.getOneStar()
                    );
                    
                    // Crear información de paginación
                    int pageSize = size != null ? size : 20;
                    int currentPage = page != null ? page : 0;
                    int totalPages = (int) Math.ceil((double) totalComments / pageSize);
                    boolean hasNext = currentPage < totalPages - 1;
                    boolean hasPrevious = currentPage > 0;
                    
                    CommentPaginationDto pagination = new CommentPaginationDto(
                            currentPage, totalPages, pageSize, totalComments, hasNext, hasPrevious
                    );
                    
                    return new WebProductCommentsDto(
                            productId,
                            product.getName(),
                            product.getImageUrl(),
                            comments,
                            totalComments,
                            averageRating,
                            ratingDistributionDto,
                            pagination
                    );
                });
    }

    /**
     * Obtiene comentarios filtrados por calificación para cliente web
     */
    public Mono<List<CommentDto>> getCommentsByRating(String productId, Integer rating, Integer page, Integer size) {
        // En un escenario real, esto sería un endpoint específico del microservicio
        return commentService.getAllCommentsByProductId(productId, page, size, "rating")
                .filter(comment -> comment.getRating() != null && comment.getRating().equals(rating))
                .collectList();
    }

    /**
     * Obtiene estadísticas detalladas de comentarios para administradores web
     */
    public Mono<CommentAnalyticsDto> getCommentAnalytics(String productId) {
        Mono<Long> totalCommentsMono = commentService.getCommentCountByProductId(productId);
        Mono<Double> averageRatingMono = commentService.getAverageRatingByProductId(productId);
        Mono<CommentService.RatingDistribution> ratingDistMono = commentService
                .getRatingDistributionByProductId(productId);

        return Mono.zip(totalCommentsMono, averageRatingMono, ratingDistMono)
                .map(tuple -> new CommentAnalyticsDto(
                        tuple.getT1(),  // totalComments
                        tuple.getT2(),  // averageRating
                        tuple.getT3().getFiveStars(),
                        tuple.getT3().getFourStars(),
                        tuple.getT3().getThreeStars(),
                        tuple.getT3().getTwoStars(),
                        tuple.getT3().getOneStar()
                ));
    }

    /**
     * Crea un nuevo comentario desde el cliente web
     */
    public Mono<CommentDto> createComment(CommentDto commentDto) {
        return commentService.createComment(commentDto);
    }

    /**
     * Actualiza un comentario existente desde el cliente web
     */
    public Mono<CommentDto> updateComment(String commentId, CommentDto commentDto) {
        return commentService.updateComment(commentId, commentDto);
    }

    /**
     * Elimina un comentario desde el cliente web (función administrativa)
     */
    public Mono<Void> deleteComment(String commentId) {
        return commentService.deleteComment(commentId);
    }

    /**
     * DTO para analíticas de comentarios específico para web
     */
    public static class CommentAnalyticsDto {
        private Long totalComments;
        private Double averageRating;
        private Integer fiveStars;
        private Integer fourStars;
        private Integer threeStars;
        private Integer twoStars;
        private Integer oneStar;

        public CommentAnalyticsDto() {}

        public CommentAnalyticsDto(Long totalComments, Double averageRating, Integer fiveStars,
                                  Integer fourStars, Integer threeStars, Integer twoStars, Integer oneStar) {
            this.totalComments = totalComments;
            this.averageRating = averageRating;
            this.fiveStars = fiveStars;
            this.fourStars = fourStars;
            this.threeStars = threeStars;
            this.twoStars = twoStars;
            this.oneStar = oneStar;
        }

        // Getters and Setters
        public Long getTotalComments() { return totalComments; }
        public void setTotalComments(Long totalComments) { this.totalComments = totalComments; }
        
        public Double getAverageRating() { return averageRating; }
        public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
        
        public Integer getFiveStars() { return fiveStars; }
        public void setFiveStars(Integer fiveStars) { this.fiveStars = fiveStars; }
        
        public Integer getFourStars() { return fourStars; }
        public void setFourStars(Integer fourStars) { this.fourStars = fourStars; }
        
        public Integer getThreeStars() { return threeStars; }
        public void setThreeStars(Integer threeStars) { this.threeStars = threeStars; }
        
        public Integer getTwoStars() { return twoStars; }
        public void setTwoStars(Integer twoStars) { this.twoStars = twoStars; }
        
        public Integer getOneStar() { return oneStar; }
        public void setOneStar(Integer oneStar) { this.oneStar = oneStar; }
    }
}
