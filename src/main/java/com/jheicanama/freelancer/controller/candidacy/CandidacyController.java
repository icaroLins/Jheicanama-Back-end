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

    @PostMapping("/candidatar/{vagaId}")
    public ResponseEntity<?> candidacyJob(Authentication authentication, @PathVariable Long vagaId) {
        try {
            String email = authentication.getName();
            Candidate candidate = candidateService.findEntityByEmail(email);

            CandidacyResponse response = candidacyService.candidatar(candidate.getId(), vagaId);

            return ResponseEntity.ok(response);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/vaga/{jobId}")
    public ResponseEntity<?> listCandidacyVacancies(Authentication authentication, @PathVariable Long jobId) {

            String email = authentication.getName();
            Contractor contractor = contractorService.contractorFindByEmail(email);

            List<CandidacyResponse> response = candidacyService.listarPorVagas(jobId);

            return ResponseEntity.ok(response);
    }

    @GetMapping("/candidato")
    public ResponseEntity<?> listCandidacyCandidate(Authentication authentication) {
        String email = authentication.getName();
        Candidate candidate = candidateService.findEntityByEmail(email);

        List<CandidacyResponse> response = candidacyService.getCandidaturasDoCandidato(candidate.getId());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/recusar/{candidacyId}")
    public ResponseEntity<?> refuseCandidacy(Authentication authentication, @PathVariable Long candidacyId) {
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        CandidacyResponse response = candidacyService.recusarCandidatura(candidacyId, contractor.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/aceitar/{candidacyId}")
    public ResponseEntity<?> aceptCandidacy(Authentication authentication, @PathVariable Long candidacyId) {
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        CandidacyResponse response = candidacyService.aceitarCandidatura(candidacyId, contractor.getId());

        return ResponseEntity.ok(response);
    }
}
