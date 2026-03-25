package com.jheicanama.freelancer.controller.job;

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
    public ResponseEntity<?> creatJob(Authentication authentication, @RequestBody JobVacancies job){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        job.setContractor(contractor);

        JobVacancies newJob = jobService.createJob(job);
        return ResponseEntity.ok(newJob);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateJob(Authentication authentication, @RequestBody JobVacancies job, @PathVariable Long id){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);
        job.setContractor(contractor);

        JobVacancies update = jobService.edidVaga(id, contractor.getId(), job);
        return ResponseEntity.ok(update);
    }

    @DeleteMapping("/delete/{jobId}")
    public ResponseEntity<Void> deleteJob(Authentication authentication, @PathVariable Long jobId){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        jobService.deleteJob(jobId, contractor.getId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get/{jobId}")
    public ResponseEntity<?> getJobById(Authentication authentication, @PathVariable Long jobId){
        String email = authentication.getName();
        Contractor contractor = contractorService.contractorFindByEmail(email);

        List<JobVacancies> jobContractors = jobService.getJobByContractor(contractor.getId());
        return ResponseEntity.ok(jobContractors);
    }
}
