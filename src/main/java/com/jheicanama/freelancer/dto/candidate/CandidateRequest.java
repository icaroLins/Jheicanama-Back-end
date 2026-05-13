package com.jheicanama.freelancer.dto.candidate;

import com.jheicanama.freelancer.dto.user.UserRequest;
import com.jheicanama.freelancer.enums.Role;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CandidateRequest extends UserRequest {
    private String cpf;
    private LocalDate dataNacimento;
}
