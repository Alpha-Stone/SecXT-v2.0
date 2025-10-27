package com.farmMart.SecXT_v20.Service;

import com.farmMart.SecXT_v20.Dto.AuthResponse;
import com.farmMart.SecXT_v20.Dto.LoginRequest;
import com.farmMart.SecXT_v20.Dto.UserRegistrationRequest;
import com.farmMart.SecXT_v20.Exceptions.AuthenticationException;
import com.farmMart.SecXT_v20.Exceptions.UserRegistrationException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakService {

    private final Keycloak keycloak;

    @Qualifier("keycloakWebClient")
    private final WebClient keycloakWebClient;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    /**
     * *  Create User in Keycloak
     */
    public String createKeycloakuser(UserRegistrationRequest request){
        try {
            RealmResource realmResource = keycloak.realm(realm);
            UsersResource usersResource = realmResource.users(); // produces json

            // create user representation
             UserRepresentation user = new UserRepresentation();
             user.setUsername(request.getUsername());
             user.setEmail(request.getEmail());
             user.setFirstName(request.getFirstName());
             user.setLastName(request.getLastName());
             user.setEnabled(true);
             user.setEmailVerified(true);

             // setting other attributes
            Map<String, List<String>> attributes = new HashMap<>();
            if (request.getPhoneNumber() != null) {
                attributes.put("phoneNumber", List.of(request.getPhoneNumber()));
            }
            if (request.getAddress() != null) {
                attributes.put("address", List.of(request.getAddress()));
            }
            user.setAttributes(attributes);

            // Creating a User
            Response response = usersResource.create(user);

            if (response.getStatus() != 201){
                log.error("Failed to create user in Keycloak. Status: {}",
                        response.getStatus());
                throw new UserRegistrationException("Failed to create user in Keycloak");
            }

            // Extract User Id
            String location = response.getLocation().getPath();
            String userId = location.substring(location.lastIndexOf('/') + 1);

            // Set password
            setPassword(usersResource, userId, request.getPassword());

            // Assign role
            assignRoleToUser(realmResource, userId, request.getRole());

            log.info("User created successfully in Keycloak with ID: {}", userId);
            return userId;
        }

        catch (Exception e) {
            log.error("Error creating user in Keycloak: ", e);
            throw new UserRegistrationException(
                    "Failed to create user: " + e.getMessage());
        }
    }



    /**
     * Setting Password for keycloak User
     */
    private void setPassword(UsersResource usersResource, String userId, String password) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);

        usersResource.get(userId).resetPassword(credential);

    }



    /**
     * Assign Role to User
     */
    private void assignRoleToUser(RealmResource realmResource, String userId, String roleName) {
        try {
            // Get the Role
            RoleRepresentation role = realmResource.roles()
                    .get(roleName)
                    .toRepresentation();

            // Assign role to User
            realmResource.users()
                    .get(userId)
                    .roles()
                    .realmLevel()
                    .add(List.of(role));

            log.info("Role {} assigned to user {}", roleName, userId);

        }
        catch (Exception e){
            log.error("Error assigning role to user {}", String.valueOf(e));
            throw new RuntimeException("Failed to assign role to user");
        }
    }



    /**
     * Authenticate User with Keycloak
     */
    public AuthResponse authenticateUser(LoginRequest request){
        try{
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("grant_type", "password");
            formData.add("client_id", clientId);
            formData.add("client_secret", clientSecret);
            formData.add("username", request.getUsername());
            formData.add("password", request.getPassword());

            Map<String, Object> tokenResponse = keycloakWebClient.post()
                    .uri("/realms/" + realm + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (tokenResponse == null)
                throw new AuthenticationException("Failed to authenticate User");

            return AuthResponse.builder()
                    .accessToken((String)tokenResponse.get("access_token"))
                    .refreshToken((String) tokenResponse.get("refresh_token"))
                    .expiresIn(((Number) tokenResponse.get("expires_in")).longValue())
                    .refreshExpiresIn(
                            ((Number) tokenResponse.get("refresh_expires_in")).longValue())
                    .tokenType("Bearer")
                    .build();
        }
        catch (Exception e){
            log.error("Error authenticating a User " + e);
            throw new AuthenticationException("Authentication failed: " + e.getMessage());
        }
    }



    /**
     * Refresh Access Token
     */
    public AuthResponse refreshToken(String refreshToken){
        try{
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("grant_type", "refresh_token");
            formData.add("client_id", clientId);
            formData.add("client_secret", clientSecret);
            formData.add("refresh_token", refreshToken);

            Map<String, Object> tokenResponse = keycloakWebClient.post()
                    .uri("/realms/" + realm + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (tokenResponse == null) {
                throw new AuthenticationException("Failed to refresh token");
            }

            return AuthResponse.builder()
                    .accessToken((String) tokenResponse.get("access_token"))
                    .refreshToken((String) tokenResponse.get("refresh_token"))
                    .expiresIn(((Number) tokenResponse.get("expires_in")).longValue())
                    .refreshExpiresIn(
                            ((Number) tokenResponse.get("refresh_expires_in")).longValue())
                    .tokenType("Bearer")
                    .build();
        } catch (Exception e) {
            log.error("Error refreshing token: ", e);
            throw new AuthenticationException("Token refresh failed: " + e.getMessage());
        }
    }



    /**
     * Logout User
     */
    public void logout(String refreshToken){
        try{
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("client_id", clientId);
            formData.add("client_secret", clientSecret);
            formData.add("refresh_token", refreshToken);

            keycloakWebClient.post()
                    .uri("/realms/" + realm + "/protocol/openid-connect/logout")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            log.info("User logged out successfully");
            System.out.println("sout stmt - User Logged out successfully !!!");
        } catch (Exception e) {
            log.error("Error logging out user: ", e);
            throw new RuntimeException("Logout failed: " + e.getMessage());
        }
    }


    /**
     * Delete user from Keycloak
     */
    public void deleteKeycloakUser(String keycloakUserId) {
        try {
            RealmResource realmResource = keycloak.realm(realm);
            UsersResource usersResource = realmResource.users();

            usersResource.delete(keycloakUserId);

            log.info("User deleted successfully from Keycloak: {}", keycloakUserId);
        } catch (Exception e) {
            log.error("Error deleting user from Keycloak: ", e);
            throw new RuntimeException("Failed to delete user from Keycloak");
        }
    }


}
