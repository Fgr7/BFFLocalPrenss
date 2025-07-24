package com.example.demo.service.bff;

import com.example.demo.dto.mobile.MobileDashboardDto;
import com.example.demo.dto.mobile.MobileDashboardDto.NotificationDto;
import com.example.demo.service.UserService;
import com.example.demo.service.OrderService;
import com.example.demo.service.ProductService;
import com.example.demo.service.NotificationService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class MobileBffService {

    private final UserService userService;
    private final OrderService orderService;
    private final ProductService productService;
    private final NotificationService notificationService;

    public MobileBffService(UserService userService, 
                           OrderService orderService,
                           ProductService productService,
                           NotificationService notificationService) {
        this.userService = userService;
        this.orderService = orderService;
        this.productService = productService;
        this.notificationService = notificationService;
    }

    public Mono<MobileDashboardDto> getMobileDashboard(String userId) {
        // Combinar datos de múltiples microservicios de forma reactiva
        Mono<com.example.demo.dto.UserDto> userMono = userService.getUserById(userId);
        
        Mono<List<com.example.demo.dto.OrderDto>> recentOrdersMono = orderService
                .getRecentOrdersByUserId(userId, 5)
                .collectList();
        
        Mono<List<com.example.demo.dto.ProductDto>> recommendedProductsMono = productService
                .getRecommendedProducts(userId)
                .take(10)
                .collectList();
        
        Mono<List<NotificationDto>> notificationsMono = notificationService
                .getUnreadNotificationsByUserId(userId)
                .take(5)
                .collectList();

        // Combinar todos los datos de forma paralela
        return Mono.zip(userMono, recentOrdersMono, recommendedProductsMono, notificationsMono)
                .map(tuple -> new MobileDashboardDto(
                        tuple.getT1(),  // user
                        tuple.getT2(),  // recentOrders
                        tuple.getT3(),  // recommendedProducts
                        tuple.getT4()   // notifications
                ));
    }

    public Mono<MobileDashboardDto> getSimpleMobileDashboard(String userId) {
        // Version simplificada con menos datos para conexiones lentas
        Mono<com.example.demo.dto.UserDto> userMono = userService.getUserById(userId);
        
        Mono<List<com.example.demo.dto.OrderDto>> recentOrdersMono = orderService
                .getRecentOrdersByUserId(userId, 3)
                .collectList();
        
        Mono<List<com.example.demo.dto.ProductDto>> recommendedProductsMono = productService
                .getRecommendedProducts(userId)
                .take(5)
                .collectList();
        
        Mono<List<NotificationDto>> notificationsMono = notificationService
                .getUnreadNotificationsByUserId(userId)
                .take(3)
                .collectList();

        return Mono.zip(userMono, recentOrdersMono, recommendedProductsMono, notificationsMono)
                .map(tuple -> new MobileDashboardDto(
                        tuple.getT1(),
                        tuple.getT2(),
                        tuple.getT3(),
                        tuple.getT4()
                ));
    }

    public Mono<List<com.example.demo.dto.ProductDto>> getProductRecommendations(String userId, Integer limit) {
        return productService.getRecommendedProducts(userId)
                .take(limit != null ? limit : 10)
                .collectList();
    }

    public Mono<List<NotificationDto>> getUserNotifications(String userId) {
        return notificationService.getNotificationsByUserId(userId)
                .collectList();
    }

    public Mono<Void> markNotificationAsRead(String notificationId) {
        return notificationService.markAsRead(notificationId);
    }
}
