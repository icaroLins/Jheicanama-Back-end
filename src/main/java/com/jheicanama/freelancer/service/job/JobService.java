package com.jheicanama.freelancer.service.job;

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

    public JobVacancies createJob(JobVacancies job){
        return jobRepository.save(job);
    }

    public List<JobVacancies> getJobByContractor(long contractorId){
        return jobRepository.findByContractor_Id(contractorId);
    }

    public List<JobVacancies> getJobByCandidate(){
        return jobRepository.findAll();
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

    public JobVacancies edidVaga(Long id, Long contractorId, JobVacancies vagaAtualizada ){
        Optional<JobVacancies> vagaOptional =  jobRepository.findById(id);

        if(vagaOptional.isEmpty()){
            throw new RuntimeException("Vaga não encontrada!");
        }

        JobVacancies vaga = vagaOptional.get();

        if(!vaga.getContractor().getId().equals(contractorId)){
            throw new RuntimeException("Você não tem permissão para editar essa vaga!");
        }

        vaga.setTitle(vagaAtualizada.getTitle());
        vaga.setDescription(vagaAtualizada.getDescription());
        vaga.setWage(vagaAtualizada.getWage());
        vaga.setArea(vagaAtualizada.getArea());

        return jobRepository.save(vaga);
    }
}
