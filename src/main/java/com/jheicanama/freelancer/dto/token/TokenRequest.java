package com.jheicanama.freelancer.dto.token;

import com.jheicanama.freelancer.enums.Role;
import lombok.Data;

@Data
public class TokenRequest {
    private String email;
    private Long userId;
    private Role roles;

    public TokenRequest(String email, Long userId, Role roles) {
        this.email = email;
        this.userId = userId;
        this.roles = roles;
    }
}
