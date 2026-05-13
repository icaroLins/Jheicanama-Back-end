package com.jheicanama.freelancer.service.job;

import com.jheicanama.freelancer.dto.job.JobRequest;
import com.jheicanama.freelancer.dto.job.JobResponse;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.repository.job.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobService {
    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository){
        this.jobRepository = jobRepository;
    }

    public JobResponse createJob(JobRequest job){
        JobVacancies jobVacancies = new JobVacancies(job.getTitle(),
                job.getDescription(), job.getWage(), job.getArea(),
                job.getContractor());

        JobVacancies newJobVacancies = jobRepository.save(jobVacancies);

        JobResponse jobResponse = new JobResponse(newJobVacancies.getDescription(), newJobVacancies.getTitle(), newJobVacancies.getWage(),
                newJobVacancies.getArea(), newJobVacancies.getId(), newJobVacancies.getContractor().getName(),
                newJobVacancies.getContractor().getEmpresa());

        return jobResponse;
    }

    public List<JobResponse> getJobByContractor(long contractorId){
        return jobRepository.findByContractor_Id(contractorId).stream().map(response ->new JobResponse(
                response.getDescription(), response.getTitle(), response.getWage(), response.getArea(), response.getId(),
                response.getContractor().getName(), response.getContractor().getEmpresa()
        )).toList();
    }

    public List<JobResponse> getJobByCandidate(){
        return jobRepository.findAll().stream().map(response ->new JobResponse(
                response.getDescription(), response.getTitle(), response.getWage(), response.getArea(), response.getId(),
                response.getContractor().getName(), response.getContractor().getEmpresa()
        )).toList();
    }

    public void deleteJob(Long jobId, Long contractorId){
        JobVacancies jobVacancies = jobRepository.findById(jobId)
                .orElseThrow(()->new RuntimeException("Job not found"));

        if(!jobVacancies.getContractor().getId().equals(contractorId)){
            throw new RuntimeException("Contractor Id doesn't match");
        }

        jobRepository.deleteById(jobId);
    }

    public JobVacancies getById(Long id){
        return jobRepository.findById(id).orElse(null);
    }

    public JobResponse edidVaga(Long id, Long contractorId, JobRequest vagaAtualizada ){
        JobVacancies jobVacancies =jobRepository.findById(id).orElseThrow(()->new RuntimeException("Job not found"));

        if(!jobVacancies.getContractor().getId().equals(contractorId)){
            throw new RuntimeException("Você não tem permissão para editar essa vaga!");
        }

        jobVacancies.setWage(vagaAtualizada.getWage());
        jobVacancies.setArea(vagaAtualizada.getArea());
        jobVacancies.setTitle(vagaAtualizada.getTitle());
        jobVacancies.setDescription(vagaAtualizada.getDescription());

        jobRepository.save(jobVacancies);

        JobResponse jobResponse = new JobResponse(jobVacancies.getDescription(),jobVacancies.getTitle(),
                jobVacancies.getWage(),jobVacancies.getArea(), jobVacancies.getId(), jobVacancies.getContractor().getName(),
                jobVacancies.getContractor().getEmpresa());

        return jobResponse;
    }
}
