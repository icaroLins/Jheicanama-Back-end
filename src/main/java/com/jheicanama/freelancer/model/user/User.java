package com.jheicanama.freelancer.model.user;


import com.jheicanama.freelancer.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@MappedSuperclass
@Getter
@Setter
public abstract class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Senha é obrigatória")
    @Column(name = "pass_word", nullable = false)
    private String passWord;

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @Email(message = "Email inválido")
    @NotBlank(message = "Email é obrigatório")
    @Column(unique = true)
    private String email;

    @Column(name = "foto_perfil")
    private String fotoPerfilUrl;

    @Enumerated(EnumType.STRING)
    private Role role;

    public User(String passWord, Long id, String name, String email, Role role, String fotoPerfilUrl) {
        this.passWord = passWord;
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.fotoPerfilUrl = fotoPerfilUrl;
    }

    public User(String passWord, String name, String email, String fotoPerfilUrl, Role role) {
        this.passWord = passWord;
        this.name = name;
        this.email = email;
        this.fotoPerfilUrl = fotoPerfilUrl;
        this.role = role;
    }

    public User() {}
}
