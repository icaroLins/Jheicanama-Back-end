package com.jheicanama.freelancer.dto.contractor;

import com.jheicanama.freelancer.dto.user.UserResponse;
import lombok.Data;

@Data
public class ContractorResponse extends UserResponse {
    private String cnpj;
    private String empresa;
    private String telefone;

    public ContractorResponse(Long id, String name, String email, String cnpj, String empresa, String telefone) {
        super(id, name, email);
        this.cnpj = cnpj;
        this.empresa = empresa;
        this.telefone = telefone;
    }

    public ContractorResponse() {
    }
}
