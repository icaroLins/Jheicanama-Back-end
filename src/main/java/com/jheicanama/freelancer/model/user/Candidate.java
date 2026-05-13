package com.jheicanama.freelancer.model.user;

import com.jheicanama.freelancer.enums.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "candidatos")
@Getter
@Setter
public class Candidate extends User{

    @NotBlank(message = "CPF é obrigatório")
    @Size(min = 11, max = 14, message = "CPF deve ter 11 caracteres")
    private String cpf;

    @Past(message = "Data de nascimento deve ser no passado")
    private LocalDate dataNacimento;

    public Candidate(String passWord, Long id, String name, String email, Role role, String fotoPerfilUrl, String cpf, LocalDate dataNacimento) {
        super(passWord, id, name, email, role, fotoPerfilUrl);
        this.cpf = cpf;
        this.dataNacimento = dataNacimento;
    }

    public Candidate(String passWord, String name, String email, String fotoPerfilUrl, Role role, String cpf, LocalDate dataNacimento) {
        super(passWord, name, email, fotoPerfilUrl, role);
        this.cpf = cpf;
        this.dataNacimento = dataNacimento;
    }

    public Candidate() {
    }
}
