package com.jheicanama.freelancer.service.candidacy;

import com.jheicanama.freelancer.dto.candidacy.CandidacyResponse;
import com.jheicanama.freelancer.dto.job.JobResponse;
import com.jheicanama.freelancer.enums.StatusCandidatura;
import com.jheicanama.freelancer.model.candidacy.Candidacy;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.repository.candidacy.CandidacyRepository;
import com.jheicanama.freelancer.repository.candidate.CandidateRepository;
import com.jheicanama.freelancer.repository.job.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidacyService {
    private final CandidacyRepository candidaturaRepository;
    private final CandidateRepository userRepository;
    private final JobRepository jobRepository;

    public CandidacyService(CandidacyRepository candidaturaRepository, CandidateRepository userRepository,
                              JobRepository jobRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    public CandidacyResponse candidatar(Long userId, Long vagaId) {
        Candidate user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario não encontrado"));

        JobVacancies vagas = jobRepository.findById(vagaId)
                .orElseThrow(() -> new RuntimeException("Vaga não encontrada"));

        Candidacy candidatura = new Candidacy();
        candidatura.setUser(user);
        candidatura.setVagas(vagas);

        candidaturaRepository.save(candidatura);

        CandidacyResponse candidacyResponse = new CandidacyResponse(candidatura.getId(),candidatura.getUser().getName(),
                candidatura.getVagas().getTitle(), candidatura.getVagas().getContractor().getName(), candidatura.getStatus()
                );

        return candidacyResponse;
    }

    public List<CandidacyResponse> listarPorVagas(Long vagaId) {
        JobVacancies vagas = jobRepository.findById(vagaId)
                .orElseThrow(() -> new RuntimeException("vaga não encontrada"));

        return candidaturaRepository.findByVagas(vagas).stream().map(response -> new CandidacyResponse(response.getId(),
                response.getUser().getName(), response.getVagas().getTitle(), response.getVagas().getContractor().getName(), response.getStatus()
        )).toList();
    }

    public CandidacyResponse aceitarCandidatura(Long candidaturaId, Long contractorId) {
        Candidacy candidatura = candidaturaRepository.findById(candidaturaId)
                .orElseThrow(() -> new RuntimeException("Candidatura não encontrada"));

        JobVacancies vaga = candidatura.getVagas();

        if (!vaga.getContractor().getId().equals(contractorId)) {
            throw new RuntimeException("Você não pode aceitar candidatos nessa vaga!");
        }

        candidatura.setStatus(StatusCandidatura.ACEITO);
        candidaturaRepository.save(candidatura);

        CandidacyResponse candidacyResponse =new CandidacyResponse(candidatura.getId(),candidatura.getUser().getName(),
                candidatura.getVagas().getTitle(), candidatura.getVagas().getContractor().getName(), candidatura.getStatus()
                );

        return candidacyResponse;
    }

    public CandidacyResponse recusarCandidatura(Long candidaturaId, Long contractorId){
        Candidacy candidatura = candidaturaRepository.findById(candidaturaId)
                .orElseThrow(()-> new RuntimeException("Candidatura não encontrada"));

        JobVacancies vaga = candidatura.getVagas();

        if(!vaga.getContractor().getId().equals(contractorId)){
            throw new RuntimeException("Você não pode recusar candidatos nessa vaga!");
        }

        candidatura.setStatus(StatusCandidatura.RECUSADO);
        candidaturaRepository.save(candidatura);
        CandidacyResponse candidacyResponse =new CandidacyResponse(candidatura.getId(),candidatura.getUser().getName(),
                candidatura.getVagas().getTitle(), candidatura.getVagas().getContractor().getName(), candidatura.getStatus()
        );

        return candidacyResponse;
    }

    public List<CandidacyResponse> getCandidaturasDoCandidato(Long candidateId) {
        Candidate candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new RuntimeException("Candidato não encontrado"));

        return candidaturaRepository.findByUser(candidate).stream().map(response -> new CandidacyResponse(
                response.getId(), response.getUser().getName(), response.getVagas().getTitle(),
                response.getVagas().getContractor().getName(), response.getStatus()
        )).toList();
    }

    public void deletarPorVaga(Long vagaId){
        candidaturaRepository.deleteByVagas_Id(vagaId);
    }
}
