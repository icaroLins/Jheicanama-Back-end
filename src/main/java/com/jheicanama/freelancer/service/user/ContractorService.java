package com.jheicanama.freelancer.service.user;

import com.jheicanama.freelancer.dto.contractor.ContractorRequest;
import com.jheicanama.freelancer.dto.contractor.ContractorResponse;
import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.dto.login.LoginResponse;
import com.jheicanama.freelancer.dto.token.TokenRequest;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.exception.conflict.ConflictException;
import com.jheicanama.freelancer.exception.notFound.NotFoundException;
import com.jheicanama.freelancer.exception.unauthorized.UnauthorizedException;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.repository.contractor.ContractorRepository;
import com.jheicanama.freelancer.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ContractorService {
    @Autowired
    private ContractorRepository contractorRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public ContractorResponse createContractor(ContractorRequest request) {
        String cleanedCnpj = request.getCnpj().replaceAll("\\D", "");
        request.setCnpj(cleanedCnpj);

        if (contractorRepository.findByEmail(request.getEmail()) != null) {
            throw new ConflictException("Email ja cadastrado!");
        }

        String passwordEncrypted = passwordEncoder.encode(request.getPassword());

        Contractor contractor = new Contractor();
        contractor.setEmail(request.getEmail());
        contractor.setCnpj(request.getCnpj());
        contractor.setEmpresa(request.getEmpresa());
        contractor.setTelefone(request.getTelefone());
        contractor.setName(request.getName());
        contractor.setFotoPerfilUrl(request.getFotoPerfil());
        contractor.setPassWord(passwordEncrypted);
        contractor.setRole(request.getRole());

        Contractor savedContractor = contractorRepository.save(contractor);

        ContractorResponse contractorResponse = new ContractorResponse();
        contractorResponse.setId(savedContractor.getId());
        contractorResponse.setCnpj(savedContractor.getCnpj());
        contractorResponse.setEmail(savedContractor.getEmail());
        contractorResponse.setTelefone(savedContractor.getTelefone());
        contractorResponse.setName(savedContractor.getName());
        contractorResponse.setEmpresa(savedContractor.getEmpresa());

        return contractorResponse;
    }

    public LoginResponse contractorLogin(LoginRequest request) {
        Contractor user = contractorRepository.findByEmail(request.getEmail());

        if (user == null) {
            throw new UnauthorizedException("Email ou Senha invalido");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassWord())) {
            throw new UnauthorizedException("Email ou Senha invalido");
        }

        TokenRequest tokenData = new TokenRequest(user.getEmail(), user.getId(), user.getRole());
        String token = jwtUtil.generationToken(tokenData);

        return new LoginResponse(token, user.getId(), user.getEmail());
    }

    public Contractor contractorFindByEmail(String email) {
        return contractorRepository.findByEmail(email);
    }

    public ContractorResponse searchByEmail(String email, Role role) {
        Contractor user = contractorRepository.findByEmailAndRole(email, role);

        if (user == null) {
            throw new NotFoundException("Contractor not found!");
        }

        ContractorResponse response = new ContractorResponse();
        response.setEmail(user.getEmail());
        response.setName(user.getName());
        response.setCnpj(user.getCnpj());
        response.setEmpresa(user.getEmpresa());
        response.setTelefone(user.getTelefone());
        response.setId(user.getId());

        return response;
    }
}
