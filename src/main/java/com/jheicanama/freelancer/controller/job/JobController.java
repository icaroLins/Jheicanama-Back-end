package com.jheicanama.freelancer.controller.job;

import com.jheicanama.freelancer.dto.job.JobRequest;
import com.jheicanama.freelancer.dto.job.JobResponse;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.service.job.JobService;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/job")
public class JobController {
    @Autowired
    private JobService jobService;
    @Autowired
    private ContractorService contractorService;

    @PostMapping("/create")
    public ResponseEntity<?> creatJob(Authentication authentication, @RequestBody JobRequest job){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        job.setContractor(contractor);

        JobResponse newJob = jobService.createJob(job);
        return ResponseEntity.ok(newJob);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateJob(Authentication authentication, @RequestBody JobRequest job, @PathVariable Long id){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);
        job.setContractor(contractor);

        JobResponse update = jobService.updateJob(id, contractor.getId(), job);
        return ResponseEntity.ok(update);
    }

    @DeleteMapping("/delete/{jobId}")
    public ResponseEntity<Void> deleteJob(Authentication authentication, @PathVariable Long jobId){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        jobService.deleteJob(jobId, contractor.getId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get")
    public ResponseEntity<?> getJobById(Authentication authentication){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        List<JobResponse> jobContractors = jobService.getJobByContractor(contractor.getId());
        return ResponseEntity.ok(jobContractors);
    }

    @GetMapping("/getcandidates")
    public ResponseEntity<?> getJobByCandidate(Authentication authentication){
        String email = authentication.getName();

        List<JobResponse> jobAll = jobService.getJobByCandidate();
        return ResponseEntity.ok(jobAll);
    }
}
