package com.farmMart.SecXT_v20.Service;

import com.farmMart.SecXT_v20.Dto.AuthResponse;
import com.farmMart.SecXT_v20.Dto.LoginRequest;
import com.farmMart.SecXT_v20.Dto.UserDto;
import com.farmMart.SecXT_v20.Dto.UserRegistrationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final KeycloakService keycloakService;

    @Qualifier("userServiceWebClient")
    private final WebClient userServiceWebClient;

    /**
     * Register a new User
     */
    public UserDto registerUser(UserRegistrationRequest request){
        try{
            // creating a user
            String keycloakUserId = keycloakService.createKeycloakuser(request);

            // prepare user data for User Management Service
            UserDto userData = UserDto.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .role(request.getRole())
                    .phoneNumber(request.getPhoneNumber())
                    .address(request.getAddress())
                    .keycloakUserId(keycloakUserId)
                    .enabled(true)
                    .build();

            // Call User Management Service to Store userData
            UserDto savedUser = userServiceWebClient.post()
                    .uri("/api/users")
                    .bodyValue(userData)
                    .retrieve()
                    .bodyToMono(UserDto.class)
                    .block();

            log.info("User registered successfully: {}", savedUser.getUsername());
            return savedUser;
        }
        catch (Exception e){
            log.error("Error during user registration: ", e);
            throw new RuntimeException("User registration failed: " + e.getMessage());
        }
    }




    /**
     * Login User
     */
    public AuthResponse loginUser(LoginRequest request){
        try{
            // Authenticate with keycloak
            AuthResponse authResponse = keycloakService.authenticateUser(request);

            // Get User Details from User Management Service
            UserDto user = userServiceWebClient.get()
                    .uri("/api/users/username/" + request.getUsername())
                    .retrieve()
                    .bodyToMono(UserDto.class)
                    .block();

            // Set user details to auth response
            authResponse.setUser(user);

            log.info("User logged in successfully: {}", user.getUsername());
            return authResponse;
        } catch (Exception e) {
            log.error("Error during login: ", e);
            throw new RuntimeException("Login failed: " + e.getMessage());
        }

    }




    /**
     * Refresh Token
     */
    public AuthResponse refreshToken(String refreshToken){
        return keycloakService.refreshToken(refreshToken);
    }




    /**
     * Logout User
     */
    public void logout(String refreshToken){
        keycloakService.logout(refreshToken);
    }
}
