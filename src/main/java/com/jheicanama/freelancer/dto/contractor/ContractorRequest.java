package com.jheicanama.freelancer.dto.contractor;

import com.jheicanama.freelancer.dto.user.UserRequest;
import com.jheicanama.freelancer.enums.Role;
import lombok.Data;

@Data
public class ContractorRequest extends UserRequest {
    private String cnpj;
    private String empresa;
    private String telefone;
}
