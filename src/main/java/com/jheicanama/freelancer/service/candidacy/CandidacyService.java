package com.jheicanama.freelancer.service.candidacy;

import com.jheicanama.freelancer.dto.candidacy.CandidacyResponse;
import com.jheicanama.freelancer.enums.CandidacyStatus;
import com.jheicanama.freelancer.exception.conflict.ConflictException;
import com.jheicanama.freelancer.exception.notFound.NotFoundException;
import com.jheicanama.freelancer.exception.unauthorized.UnauthorizedException;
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
    private final CandidacyRepository candidacyRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;

    public CandidacyService(
            CandidacyRepository candidacyRepository,
            CandidateRepository candidateRepository,
            JobRepository jobRepository
    ) {
        this.candidacyRepository = candidacyRepository;
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
    }

    public CandidacyResponse apply(Long candidateId, Long jobId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Usuario nao encontrado"));

        JobVacancies job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Vaga nao encontrada"));

        boolean candidateAlreadyApplied = candidacyRepository.existsByUserAndJob(candidate, job);

        if (candidateAlreadyApplied) {
            throw new ConflictException("Voce ja se candidatou nessa vaga");
        }

        Candidacy candidacy = new Candidacy();
        candidacy.setUser(candidate);
        candidacy.setJob(job);

        candidacyRepository.save(candidacy);

        return toResponse(candidacy);
    }

    public List<CandidacyResponse> listByJob(Long jobId) {
        JobVacancies job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Vaga nao encontrada"));

        return candidacyRepository.findByJob(job)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CandidacyResponse acceptCandidacy(Long candidacyId, Long contractorId) {
        return processCandidacy(candidacyId, contractorId, CandidacyStatus.ACCEPTED);
    }

    public CandidacyResponse rejectCandidacy(Long candidacyId, Long contractorId) {
        return processCandidacy(candidacyId, contractorId, CandidacyStatus.REJECTED);
    }

    public List<CandidacyResponse> listByCandidate(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidato nao encontrado"));

        return candidacyRepository.findByUser(candidate)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void deleteByJob(Long jobId) {
        candidacyRepository.deleteByJob_Id(jobId);
    }

    private CandidacyResponse processCandidacy(Long candidacyId, Long contractorId, CandidacyStatus status) {
        Candidacy candidacy = candidacyRepository.findById(candidacyId)
                .orElseThrow(() -> new NotFoundException("Candidatura nao encontrada"));

        JobVacancies job = candidacy.getJob();

        if (!job.getContractor().getId().equals(contractorId)) {
            throw new UnauthorizedException("Voce nao pode alterar candidatos nessa vaga");
        }

        if (!CandidacyStatus.PENDING.equals(candidacy.getStatus())) {
            throw new ConflictException("Candidatura ja foi processada");
        }

        candidacy.setStatus(status);
        candidacyRepository.save(candidacy);

        return toResponse(candidacy);
    }

    private CandidacyResponse toResponse(Candidacy candidacy) {
        return new CandidacyResponse(
                candidacy.getId(),
                candidacy.getUser().getName(),
                candidacy.getJob().getTitle(),
                candidacy.getJob().getContractor().getName(),
                candidacy.getStatus()
        );
    }
}
