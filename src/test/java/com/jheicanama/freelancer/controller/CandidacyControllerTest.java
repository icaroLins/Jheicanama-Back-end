package com.jheicanama.freelancer.controller;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.candidacy.Candidacy;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.repository.candidacy.CandidacyRepository;
import com.jheicanama.freelancer.repository.candidate.CandidateRepository;
import com.jheicanama.freelancer.repository.contractor.ContractorRepository;
import com.jheicanama.freelancer.repository.job.JobRepository;
import com.jheicanama.freelancer.service.job.JobService;
import com.jheicanama.freelancer.service.user.CandidateService;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CandidacyControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CandidateService candidateService;
    @Autowired
    private ContractorRepository contractorRepository;
    @Autowired
    private CandidateRepository candidateRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private ContractorService contractorService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private CandidacyRepository candidacyRepository;

    private String senha;

    @BeforeEach
    void setup(){
        senha = passwordEncoder.encode("123456");
    }

    private Contractor createContractor(){
        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com",
                "", Role.CONTRACTOR, "123456", "Linns",
                "61 9 81037781");

        return contractorRepository.save(contractor);
    }

    private Candidate createCandidate(){
        Candidate candidate = new Candidate(senha, "Ícaro Lins Gomes", "icaro@email.com",
                "", Role.CANDIDATE,"081.465.061-94",
                LocalDate.parse("2007-01-30"));

        return candidateRepository.save(candidate);
    }

    private JobVacancies createJobVacancies(Contractor contractor){
        JobVacancies jobVacancies = new JobVacancies("Teste", "Exemplo de um teste",
                2000.00, "TI", contractor);

        return jobRepository.save(jobVacancies);
    }

    private String candidateToken(Candidate candidate) {
        LoginRequest request = new LoginRequest();

        request.setEmail(candidate.getEmail());
        request.setPassword("123456");

        return candidateService.login(request).getToken();
    }

    private String contractorToken(Contractor contractor) {
        LoginRequest request = new LoginRequest();

        request.setEmail(contractor.getEmail());
        request.setPassword("123456");

        return contractorService.contractorLogin(request).getToken();
    }

    private Candidacy createCandidacy(Candidate candidate, JobVacancies jobVacancies) {
        Candidacy candidacy = new Candidacy(candidate, jobVacancies);

        return candidacyRepository.save(candidacy);
    }

    @Test
    @Transactional
    void shouldCreateCandidacySuccessfully() throws Exception {

        Contractor contractor =  createContractor();

        Candidate candidate =  createCandidate();

        JobVacancies jobVacancies = createJobVacancies(contractor);

        String token = candidateToken(candidate);

        mockMvc.perform(post("/candidacy/candidatar/"+jobVacancies.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print());

    }

    @Test
    @Transactional
    void sholdListCandidacyCandidate() throws Exception {
        Contractor contractor = createContractor();

        Candidate candidate = createCandidate();

        JobVacancies jobVacancies = createJobVacancies(contractor);

        //2° vaga de emprego.
        JobVacancies jobVacancies2 = new JobVacancies("Teste2", "Exemplo de um teste2",
                3000.00, "TI", contractor);
        jobRepository.save(jobVacancies2);

        //1° candidatura na primeira vaga de emprego
        Candidacy candidacy = createCandidacy(candidate, jobVacancies2);

        //2° candidatura na segunda vaga de emprego
        Candidacy candidacy2 = createCandidacy(candidate, jobVacancies2);

        String token = candidateToken(candidate);

        mockMvc.perform(get("/candidacy/candidato")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(candidacy.getId()))
                .andExpect(jsonPath("$[1].id").value(candidacy2.getId()))
                .andDo(print());
    }


    @Test
    @Transactional
    void shouldListCandidacyJob() throws Exception {
        Contractor contractor = createContractor();

        Candidate candidate = createCandidate();

        JobVacancies jobVacancies = createJobVacancies(contractor);

        //Criando a 2° vaga de emprego
        JobVacancies jobVacancies2 = new JobVacancies("Teste2", "Exemplo de um teste2",
                3000.00, "TI", contractor);
        jobRepository.save(jobVacancies2);

        Candidacy candidacy = createCandidacy(candidate, jobVacancies);

        Candidacy candidacy2 = createCandidacy(candidate, jobVacancies2);

        String token = contractorToken(contractor);

        mockMvc.perform(get("/candidacy/vaga/"+jobVacancies.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobTitle").value("Teste"))
                .andDo(print());
    }

    @Test
    @Transactional
    void sholdAceptCandidacy() throws Exception {
        Contractor contractor = createContractor();

        Candidate candidate = createCandidate();

        JobVacancies jobVacancies = createJobVacancies(contractor);

        String token = contractorToken(contractor);

        Candidacy candidacy = createCandidacy(candidate, jobVacancies);

        mockMvc.perform(put("/candidacy/aceitar/" + candidacy.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.status").value("ACEITO"));
    }

    @Test
    @Transactional
    void sholdRecuseCandidacy() throws Exception {
        Contractor contractor = createContractor();

        Candidate candidate = createCandidate();

        JobVacancies jobVacancies = createJobVacancies(contractor);

        String token = contractorToken(contractor);

        Candidacy candidacy = createCandidacy(candidate, jobVacancies);

        mockMvc.perform(put("/candidacy/recusar/" + candidacy.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.status").value("RECUSADO"));
    }
}
