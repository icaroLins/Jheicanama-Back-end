package com.jheicanama.freelancer.repository.job;

import com.jheicanama.freelancer.model.job.JobVacancies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<JobVacancies, Long> {
    List<JobVacancies> findByContractor_Id(Long contractorId);
}
