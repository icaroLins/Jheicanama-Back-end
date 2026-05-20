package com.jheicanama.freelancer.dto.user;

import com.jheicanama.freelancer.enums.Role;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;
    @NotBlank(message = "Senha é obrigatória")
    @Column(name = "pass_word", nullable = false)
    private String password;
    @Email(message = "Email inválido")
    @NotBlank(message = "Email é obrigatório")
    private String email;
    private String fotoPerfil;
    private Role role;
}
