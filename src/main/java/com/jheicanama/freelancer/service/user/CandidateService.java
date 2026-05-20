package com.jheicanama.freelancer.service.user;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.dto.token.TokenRequest;
import com.jheicanama.freelancer.dto.login.LoginResponse;
import com.jheicanama.freelancer.dto.candidate.CandidateRequest;
import com.jheicanama.freelancer.dto.candidate.CandidateResponse;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.exception.base.BusinessException;
import com.jheicanama.freelancer.exception.conflict.ConflictException;
import com.jheicanama.freelancer.exception.notFound.NotFoundException;
import com.jheicanama.freelancer.exception.unauthorized.UnauthorizedException;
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
            throw new BusinessException("CPF invalido!");
        }

        if(candidateRepository.findByCpf(candidateRequest.getCpf()) != null){
            throw new ConflictException("CPF ja cadastrado!");
        }
        if(candidateRepository.findByEmail(candidateRequest.getEmail()) != null){
            throw new ConflictException("Email ja cadastrado!");
        }

        String passwordEncrypted = passwordEncoder.encode(candidateRequest.getPassword());

        Candidate candidate = new Candidate();
        candidate.setEmail(candidateRequest.getEmail());
        candidate.setCpf(candidateRequest.getCpf());
        candidate.setPassWord(passwordEncrypted);
        candidate.setName(candidateRequest.getName());
        candidate.setFotoPerfilUrl(candidateRequest.getFotoPerfil());
        candidate.setDataNacimento(candidateRequest.getDataNacimento());
        candidate.setRole(candidateRequest.getRole());

        Candidate candidateSave = candidateRepository.save(candidate);

        CandidateResponse candidateResponse = new CandidateResponse();
        candidateResponse.setId(candidateSave.getId());
        candidateResponse.setEmail(candidateSave.getEmail());
        candidateResponse.setName(candidateSave.getName());
        candidateResponse.setCpf(candidateSave.getCpf());
        candidateResponse.setDataNascimento(candidateSave.getDataNacimento());

        return candidateResponse;
    }

    public LoginResponse login(LoginRequest request) {
        String token;
        Candidate user = candidateRepository.findByEmail(request.getEmail());

        if (user == null) {
            throw new UnauthorizedException("Email ou Senha invalido");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassWord())) {
            throw new RuntimeException("Email ou Senha invalido");
        }


        TokenRequest tokenRequest = new TokenRequest(user.getEmail(),user.getId(),user.getRole());

        token = jwtUtil.generationToken(tokenRequest);

        return new LoginResponse(token, user.getId(), user.getEmail());
    }
    public Candidate findEntityByEmail(String email) {
        Candidate candidate = candidateRepository.findByEmail(email);

        if (candidate == null) {
            throw new NotFoundException("Usuario nao encontrado");
        }

        return candidate;
    }



    public CandidateResponse searchByEmail (String email ) {
        Candidate candidate = candidateRepository.findByEmail(email);

        if(candidate == null){
            throw new NotFoundException("Candidato não encontrado!");
        }

        CandidateResponse candidateResponse = new CandidateResponse();

        candidateResponse.setId(candidate.getId());
        candidateResponse.setEmail(candidate.getEmail());
        candidateResponse.setName(candidate.getName());
        candidateResponse.setCpf(candidate.getCpf());
        candidateResponse.setDataNascimento(candidate.getDataNacimento());

        return  candidateResponse;
    }
}
