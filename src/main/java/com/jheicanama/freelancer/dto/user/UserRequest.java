package com.jheicanama.freelancer.dto.user;

import com.jheicanama.freelancer.enums.Role;
import lombok.Data;

@Data
public class UserRequest {
    private String name;
    private String password;
    private String email;
    private String fotoPerfil;
    private Role role;
}
