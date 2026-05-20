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
    Optional<Candidacy> findByUserAndJob(Candidate user, JobVacancies job);
    boolean existsByUserAndJob(Candidate user, JobVacancies job);
    List<Candidacy> findByUser(Candidate user);
    List<Candidacy> findByJob(JobVacancies job);
    void deleteByJob(JobVacancies job);
    void deleteByJob_Id(Long jobId);
}
