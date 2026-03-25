package com.jheicanama.freelancer.controller.contractor;

import com.jheicanama.freelancer.dto.contractor.ContractorRequest;
import com.jheicanama.freelancer.dto.contractor.ContractorResponse;
import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.dto.login.LoginResponse;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/contractor")
public class ContractorController {

    @Autowired
    private ContractorService contractorService;

    @PostMapping("/create")
    public ResponseEntity<?> createContractor(ContractorRequest contractor) {
        try {
            ContractorResponse contractorResponse = contractorService.createContractor(contractor);
            return ResponseEntity.ok(contractorResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginContractor(LoginRequest request) {
        try {
            LoginResponse login = contractorService.contractorLogin(request);
            return ResponseEntity.ok(login);
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> findContractor(Authentication authentication) {
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);
        ContractorResponse response = contractorService.searchByEmail(email,contractor.getRole());

        return ResponseEntity.ok(response);
    }
}
