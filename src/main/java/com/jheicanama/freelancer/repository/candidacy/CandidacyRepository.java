package com.jheicanama.freelancer.repository.candidacy;

import com.jheicanama.freelancer.model.candidacy.Candidacy;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CandidacyRepository extends JpaRepository<Candidacy, Long> {
    Optional<Candidacy> findByUserAndVagas(Candidate user, JobVacancies vagas);
    List<Candidacy> findByUser(Candidate user);
    List<Candidacy> findByVagas(JobVacancies vagas);
    void deleteByVagas(JobVacancies vagas);
    void deleteByVagas_Id(Long vagaId);
}
