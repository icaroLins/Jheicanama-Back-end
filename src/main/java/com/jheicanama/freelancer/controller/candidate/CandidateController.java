package com.jheicanama.freelancer.controller.candidate;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.dto.login.LoginResponse;
import com.jheicanama.freelancer.dto.candidate.CandidateRequest;
import com.jheicanama.freelancer.dto.candidate.CandidateResponse;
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
    public ResponseEntity<?> createCandidate(@RequestBody @Valid CandidateRequest candidate) {
        CandidateResponse response = candidateService.createCandidate(candidate);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request) {
        LoginResponse loginResponse = candidateService.login(request);
        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<?> findCandidadate(Authentication authentication) {
        String email = authentication.getName();

        CandidateResponse response = candidateService.searchByEmail(email);

        return ResponseEntity.ok(response);
    }
}
