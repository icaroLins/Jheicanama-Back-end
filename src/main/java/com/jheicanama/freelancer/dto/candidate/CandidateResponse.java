package com.jheicanama.freelancer.dto.candidate;

import com.jheicanama.freelancer.dto.user.UserResponse;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CandidateResponse extends UserResponse {
    private LocalDate dataNascimento;
    private String cpf;

    public CandidateResponse(Long id, String name, String email, LocalDate dataNascimento, String cpf) {
        super(id, name, email);
        this.dataNascimento = dataNascimento;
        this.cpf = cpf;
    }

    public CandidateResponse() {
    }
}
