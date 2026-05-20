package com.jheicanama.freelancer.service.job;

import com.jheicanama.freelancer.dto.job.JobRequest;
import com.jheicanama.freelancer.dto.job.JobResponse;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.repository.job.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {
    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public JobResponse createJob(JobRequest job) {
        JobVacancies jobVacancies = new JobVacancies(
                job.getTitle(),
                job.getDescription(),
                job.getWage(),
                job.getArea(),
                job.getContractor()
        );

        JobVacancies savedJob = jobRepository.save(jobVacancies);

        return toResponse(savedJob);
    }

    public List<JobResponse> getJobByContractor(long contractorId) {
        return jobRepository.findByContractor_Id(contractorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<JobResponse> getJobByCandidate() {
        return jobRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void deleteJob(Long jobId, Long contractorId) {
        JobVacancies jobVacancies = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!jobVacancies.getContractor().getId().equals(contractorId)) {
            throw new RuntimeException("Contractor Id doesn't match");
        }

        jobRepository.deleteById(jobId);
    }

    public JobVacancies getById(Long id) {
        return jobRepository.findById(id).orElse(null);
    }

    public JobResponse updateJob(Long id, Long contractorId, JobRequest updatedJob) {
        JobVacancies jobVacancies = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!jobVacancies.getContractor().getId().equals(contractorId)) {
            throw new RuntimeException("You do not have permission to edit this job");
        }

        jobVacancies.setWage(updatedJob.getWage());
        jobVacancies.setArea(updatedJob.getArea());
        jobVacancies.setTitle(updatedJob.getTitle());
        jobVacancies.setDescription(updatedJob.getDescription());

        jobRepository.save(jobVacancies);

        return toResponse(jobVacancies);
    }

    private JobResponse toResponse(JobVacancies jobVacancies) {
        return new JobResponse(
                jobVacancies.getDescription(),
                jobVacancies.getTitle(),
                jobVacancies.getWage(),
                jobVacancies.getArea(),
                jobVacancies.getId(),
                jobVacancies.getContractor().getName(),
                jobVacancies.getContractor().getEmpresa()
        );
    }
}
