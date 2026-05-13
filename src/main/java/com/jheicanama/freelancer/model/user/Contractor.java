package com.jheicanama.freelancer.model.user;

import com.jheicanama.freelancer.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "contratantes")
@Getter
@Setter
public class Contractor extends User{

    @Column(nullable = true, unique = true)
    private String cnpj;

    @Column(nullable = false)
    private String empresa;

    @Column(nullable = false)
    private String telefone;

    public Contractor(String passWord, Long id, String name, String email, Role role, String fotoPerfilUrl, String cnpj, String empresa, String telefone) {
        super(passWord, id, name, email, role, fotoPerfilUrl);
        this.cnpj = cnpj;
        this.empresa = empresa;
        this.telefone = telefone;
    }

    public Contractor(String passWord, String name, String email, String fotoPerfilUrl, Role role, String cnpj, String empresa, String telefone) {
        super(passWord, name, email, fotoPerfilUrl, role);
        this.cnpj = cnpj;
        this.empresa = empresa;
        this.telefone = telefone;
    }

    public Contractor() {
    }
}
