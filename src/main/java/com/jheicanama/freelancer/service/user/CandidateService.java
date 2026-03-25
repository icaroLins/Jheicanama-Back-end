package com.jheicanama.freelancer.service.user;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.dto.token.TokenRequest;
import com.jheicanama.freelancer.dto.login.LoginResponse;
import com.jheicanama.freelancer.dto.user.CandidateRequest;
import com.jheicanama.freelancer.dto.user.CandidateResponse;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.repository.candidate.CandidateRepository;
import com.jheicanama.freelancer.security.JwtUtil;
import com.jheicanama.freelancer.validator.ValidatorCpf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CandidateService {
    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public CandidateResponse createCandidate(CandidateRequest candidateRequest) {
        String cpfLimpo = candidateRequest.getCpf().replaceAll("\\D", "");
        candidateRequest.setCpf(cpfLimpo);

        if(!ValidatorCpf.isValid(candidateRequest.getCpf())){
            throw new RuntimeException("CPF invalido!");
        }

        if(candidateRepository.findByCpf(candidateRequest.getCpf()) != null){
            throw new RuntimeException("CPF ja cadastrado!");
        }
        if(candidateRepository.findByEmail(candidateRequest.getEmail()) != null){
            throw new RuntimeException("Email ja cadastrado!");
        }

        String passwordEncrypted = passwordEncoder.encode(candidateRequest.getPassword());

        Candidate candidate = new Candidate();
        candidate.setEmail(candidateRequest.getEmail());
        candidate.setCpf(candidateRequest.getCpf());
        candidate.setPassWord(passwordEncrypted);
        candidate.setName(candidateRequest.getName());
        candidate.setFotoPerfilUrl(candidateRequest.getFotoPerfil());
        candidate.setDataNacimento(candidateRequest.getDataNascimento());
        candidate.setRole(candidateRequest.getRole());

        Candidate candidateSave = candidateRepository.save(candidate);

        CandidateResponse candidateResponse = new CandidateResponse();
        candidateResponse.setId(candidateSave.getId());
        candidateResponse.setEmail(candidateSave.getEmail());
        candidateResponse.setName(candidateSave.getName());
        candidateResponse.setCpf(candidateSave.getCpf());
        candidateResponse.setDataNascimento(candidateSave.getDataNacimento());
        candidateResponse.setFotoPerfil(candidateSave.getFotoPerfilUrl());

        return candidateResponse;
    }

    public LoginResponse login(LoginRequest request) {
        String token;
        Candidate user = candidateRepository.findByEmail(request.getEmail());

        if (user == null) {
            throw new RuntimeException("Email incorreto");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassWord())) {
            throw new RuntimeException("Senha incorreta");
        }

        TokenRequest tokenRequest = new TokenRequest(user.getEmail(),user.getId(),user.getRole());

        token = jwtUtil.generationToken(tokenRequest);

        return new LoginResponse(token, user.getId(), user.getEmail());
    }

    public Candidate findEntityByEmail(String email) {
        return candidateRepository.findByEmail(email);
    }

    public CandidateResponse searchByEmail (String email, Role role) {
        Candidate candidate = candidateRepository.findByEmailAndRole(email, role);

        CandidateResponse candidateResponse = new CandidateResponse();

        candidateResponse.setId(candidate.getId());
        candidateResponse.setEmail(candidate.getEmail());
        candidateResponse.setName(candidate.getName());
        candidateResponse.setCpf(candidate.getCpf());
        candidateResponse.setFotoPerfil(candidate.getFotoPerfilUrl());
        candidateResponse.setDataNascimento(candidate.getDataNacimento());

        return  candidateResponse;
    }
}
