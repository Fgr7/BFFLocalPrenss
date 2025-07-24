package com.example.demo.service;

import com.example.demo.dto.UserDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Service
public class UserService {

    private final WebClient webClient;
    private final String userServiceUrl;

    public UserService(WebClient.Builder webClientBuilder, 
                      @Value("${microservices.user-service.url:http://localhost:8081}") String userServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(userServiceUrl).build();
        this.userServiceUrl = userServiceUrl;
    }

    public Mono<UserDto> getUserById(String userId) {
        return webClient.get()
                .uri("/api/users/{id}", userId)
                .retrieve()
                .bodyToMono(UserDto.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofMillis(100)))
                .onErrorResume(throwable -> {
                    // Fallback response
                    return Mono.just(new UserDto(userId, "unknown", "unknown@email.com", 
                                               "Unknown", "User", "/default-avatar.png"));
                });
    }

    public Flux<UserDto> getAllUsers() {
        return webClient.get()
                .uri("/api/users")
                .retrieve()
                .bodyToFlux(UserDto.class)
                .timeout(Duration.ofSeconds(10))
                .retryWhen(Retry.backoff(3, Duration.ofMillis(100)))
                .onErrorResume(throwable -> Flux.empty());
    }

    public Mono<UserDto> createUser(UserDto userDto) {
        return webClient.post()
                .uri("/api/users")
                .bodyValue(userDto)
                .retrieve()
                .bodyToMono(UserDto.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofMillis(100)));
    }

    public Mono<UserDto> updateUser(String userId, UserDto userDto) {
        return webClient.put()
                .uri("/api/users/{id}", userId)
                .bodyValue(userDto)
                .retrieve()
                .bodyToMono(UserDto.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofMillis(100)));
    }

    public Mono<Void> deleteUser(String userId) {
        return webClient.delete()
                .uri("/api/users/{id}", userId)
                .retrieve()
                .bodyToMono(Void.class)
                .timeout(Duration.ofSeconds(5))
                .retryWhen(Retry.backoff(3, Duration.ofMillis(100)));
    }
}
