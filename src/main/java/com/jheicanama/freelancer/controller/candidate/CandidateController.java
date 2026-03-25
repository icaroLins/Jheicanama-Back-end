package com.jheicanama.freelancer.controller.candidate;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.dto.login.LoginResponse;
import com.jheicanama.freelancer.dto.user.CandidateRequest;
import com.jheicanama.freelancer.dto.user.CandidateResponse;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.service.user.CandidateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/candidate")
public class CandidateController {
    @Autowired
    private CandidateService candidateService;

    @PostMapping("/create")
    public ResponseEntity<?> cadastrar(@RequestBody @Valid CandidateRequest candidate) {
        try {
            CandidateResponse response =candidateService.createCandidate(candidate);

            return ResponseEntity.ok(response);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request) {
        try {
            LoginResponse valida = candidateService.login(request);
            return ResponseEntity.ok(valida);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/me/{role}")
    public ResponseEntity<?> findCandidadate(Authentication authentication, @PathVariable Role  role) {
        String email = authentication.getName();

        CandidateResponse response =candidateService.searchByEmail(email, role);

        return ResponseEntity.ok(response);
    }
}
