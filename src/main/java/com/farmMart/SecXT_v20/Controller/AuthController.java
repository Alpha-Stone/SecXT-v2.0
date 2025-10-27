package com.farmMart.SecXT_v20.Controller;

import com.farmMart.SecXT_v20.Dto.*;
import com.farmMart.SecXT_v20.Service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDto>> register(
            @Valid @RequestBody UserRegistrationRequest request ) {
        try{
            UserDto user  = authService.registerUser(request);
            ApiResponse<UserDto> response = new ApiResponse<>(
                    true, "User registered Successfully", user);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Registration failed" + e);
            ApiResponse<UserDto> response = new ApiResponse<>(false, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request){
        try{
            AuthResponse authResponse = authService.loginUser(request);
            ApiResponse<AuthResponse> response = new ApiResponse<>(
                    true, "Login Successful", authResponse);
            return ResponseEntity.ok(response);
        }
        catch (Exception e){
            log.error("Login failed: ", e);
            ApiResponse<AuthResponse> response = new ApiResponse<>(false, e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }


    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        try {
            AuthResponse authResponse = authService.refreshToken(
                    request.getRefreshToken());
            ApiResponse<AuthResponse> response = new ApiResponse<>(
                    true, "Token refreshed successfully", authResponse);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Token refresh failed: ", e);
            ApiResponse<AuthResponse> response = new ApiResponse<>(false, e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }


    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody LogoutRequest request) {
        try {
            authService.logout(request.getRefreshToken());
            ApiResponse<Void> response = new ApiResponse<>(true, "Logout successful");
            System.out.println("*******************************************************");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Logout failed: ", e);
            ApiResponse<Void> response = new ApiResponse<>(false, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }




}
