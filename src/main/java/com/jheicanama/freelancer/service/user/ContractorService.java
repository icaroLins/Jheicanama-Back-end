package com.jheicanama.freelancer.service.user;

import com.jheicanama.freelancer.dto.contractor.ContractorRequest;
import com.jheicanama.freelancer.dto.contractor.ContractorResponse;
import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.dto.login.LoginResponse;
import com.jheicanama.freelancer.dto.token.TokenRequest;
import com.jheicanama.freelancer.enums.Role;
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

    public ContractorResponse createContractor(ContractorRequest user) {
        String cnpjLimpo = user.getCnpj().replaceAll("\\D", "");
        user.setCnpj(cnpjLimpo);

        if(contractorRepository.findByCnpj(cnpjLimpo) != null){
            throw new RuntimeException("CNPJ já cadastrado!");
        }
        if(contractorRepository.findByEmail(user.getEmail())!=null){
            throw new RuntimeException("Email já cadastrado!");
        }

            String passwordEncrypted = passwordEncoder.encode(user.getPassword());

        Contractor contractor = new Contractor();

        contractor.setEmail(user.getEmail());
        contractor.setCnpj(user.getCnpj());
        contractor.setEmpresa(user.getEmpresa());
        contractor.setTelefone(user.getTelefone());
        contractor.setName(user.getNome());
        contractor.setFotoPerfilUrl(user.getFotoPerfil());
        contractor.setPassWord(passwordEncrypted);
        contractor.setRole(user.getRole());

        Contractor savedContractor = contractorRepository.save(contractor);

        ContractorResponse contractorResponse = new ContractorResponse();

        contractorResponse.setCnpj(savedContractor.getCnpj());
        contractorResponse.setEmail(savedContractor.getEmail());
        contractorResponse.setTelefone(savedContractor.getTelefone());
        contractorResponse.setNome(savedContractor.getName());
        contractorResponse.setEmpresa(savedContractor.getEmpresa());
        contractorResponse.setFotoPerfil(savedContractor.getFotoPerfilUrl());

        return contractorResponse;
    }

    public LoginResponse contractorLogin(LoginRequest request) {
        String token;
        Contractor user = contractorRepository.findByEmail(request.getEmail());

        if (user == null) {
            throw new RuntimeException("Email incorreto");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassWord())) {
            throw new RuntimeException("Senha incorreta");
        }

        TokenRequest tokenData = new TokenRequest(user.getEmail(),user.getId(),user.getRole());

        token = jwtUtil.generationToken(tokenData);

        return new LoginResponse(token, user.getId(), user.getEmail());
    }

    public Contractor contractorFindByEmail(String email) {
        return contractorRepository.findByEmail(email);
    }

    public ContractorResponse searchByEmail(String email, Role role) {
        Contractor user = contractorRepository.findByEmailAndRole(email, role);

        ContractorResponse response = new ContractorResponse();

        response.setEmail(user.getEmail());
        response.setNome(user.getName());
        response.setFotoPerfil(user.getFotoPerfilUrl());
        response.setCnpj(user.getCnpj());
        response.setEmpresa(user.getEmpresa());
        response.setTelefone(user.getTelefone());

        return response;
    }
}
