package edu.uoc.epcsd.user.application.rest.response;

import edu.uoc.epcsd.user.domain.User;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {

    private Long id;
    private String email;
    private String role;

    public static AuthResponse fromUser(User user) {
        return AuthResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
