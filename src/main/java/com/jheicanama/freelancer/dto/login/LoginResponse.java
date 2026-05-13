package com.jheicanama.freelancer.dto.login;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Long userId;
    private String email;

    public LoginResponse(String token, Long userId, String email) {
        this.token = token;
        this.userId = userId;
        this.email = email;
    }
}
