package com.farmMart.SecXT_v20.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private String id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private String phoneNumber;
    private String address;
    private Boolean enabled;
    private String keycloakUserId;

}
