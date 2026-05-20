package com.jheicanama.freelancer.controller.candidacy;

import com.jheicanama.freelancer.dto.candidacy.CandidacyResponse;
import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.service.candidacy.CandidacyService;
import com.jheicanama.freelancer.service.user.CandidateService;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/candidacy")
public class CandidacyController {
    @Autowired
    private CandidacyService candidacyService;
    @Autowired
    private CandidateService candidateService;
    @Autowired
    private ContractorService contractorService;

    @PostMapping("/candidatar/{jobId}")
    public ResponseEntity<?> applyToJob(Authentication authentication, @PathVariable Long jobId) {
        String email = authentication.getName();
        Candidate candidate = candidateService.findEntityByEmail(email);

        CandidacyResponse response = candidacyService.apply(candidate.getId(), jobId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/vaga/{jobId}")
    public ResponseEntity<?> listByJob(Authentication authentication, @PathVariable Long jobId) {

            String email = authentication.getName();
            Contractor contractor = contractorService.contractorFindByEmail(email);

            List<CandidacyResponse> response = candidacyService.listByJob(jobId);

            return ResponseEntity.ok(response);
    }

    @GetMapping("/candidato")
    public ResponseEntity<?> listByCandidate(Authentication authentication) {
        String email = authentication.getName();
        Candidate candidate = candidateService.findEntityByEmail(email);

        List<CandidacyResponse> response = candidacyService.listByCandidate(candidate.getId());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/recusar/{candidacyId}")
    public ResponseEntity<?> rejectCandidacy(Authentication authentication, @PathVariable Long candidacyId) {
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        CandidacyResponse response = candidacyService.rejectCandidacy(candidacyId, contractor.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/aceitar/{candidacyId}")
    public ResponseEntity<?> acceptCandidacy(Authentication authentication, @PathVariable Long candidacyId) {
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        CandidacyResponse response = candidacyService.acceptCandidacy(candidacyId, contractor.getId());

        return ResponseEntity.ok(response);
    }
}
