package com.jheicanama.freelancer.model.user;

import com.jheicanama.freelancer.enums.Role;
import jakarta.persistence.*;

@Entity
@Table(name = "contratantes")
public class Contractor extends User{

    @Column(nullable = true, unique = true)
    private String cnpj;

    @Column(nullable = false)
    private String empresa;

    @Column(nullable = false)
    private String telefone;

    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
}
