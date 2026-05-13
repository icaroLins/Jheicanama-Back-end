package com.jheicanama.freelancer.controller;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.repository.contractor.ContractorRepository;
import com.jheicanama.freelancer.repository.job.JobRepository;
import com.jheicanama.freelancer.service.job.JobService;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobService jobService;
    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ContractorRepository contractorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ContractorService contractorService;

    @Test
    @Transactional
    void shouldCreateJob() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com", "", Role.CONTRACTOR, "123456", "Linns", "61 9 81037781");
        contractorRepository.save(contractor);

        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setPassword("123456");
        loginRequest.setEmail(contractor.getEmail());

        String token = contractorService.contractorLogin(loginRequest).getToken();

        String json = """
                {
                "title": "Dev Junior",
                "description": "Dev Junior",
                "wage": 3200.00,
                "area": "Desenvolvedor"
                }
                """;

        mockMvc.perform(post("/job/create")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk());

        assertEquals(1, jobRepository.count());
    }

    @Test
    @Transactional
    void sholdListJobs() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com", "", Role.CONTRACTOR, "123456", "Linns", "61 9 81037781");
        contractorRepository.save(contractor);

        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setPassword("123456");
        loginRequest.setEmail(contractor.getEmail());

        String token = contractorService.contractorLogin(loginRequest).getToken();

        JobVacancies jobVacancies = new JobVacancies("Teste", "Exemplo de um teste", 2000.00, "TI", contractor);

        jobRepository.save(jobVacancies);

        mockMvc.perform(get("/job/get")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.[0].id").value(jobVacancies.getId()))
                .andExpect(jsonPath("$.[0].title").value(jobVacancies.getTitle()));
    }

    @Test
    @Transactional
    void shouldDeleteJob() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com", "", Role.CONTRACTOR, "123456", "Linns", "61 9 81037781");
        contractorRepository.save(contractor);

        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setPassword("123456");
        loginRequest.setEmail(contractor.getEmail());

        String token = contractorService.contractorLogin(loginRequest).getToken();

        JobVacancies jobVacancies = new JobVacancies("Teste", "Exemplo de um teste", 2000.00, "TI", contractor);

        jobRepository.save(jobVacancies);

        mockMvc.perform(delete("/job/delete/"+ jobVacancies.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldUpdateJob() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com", "", Role.CONTRACTOR, "123456", "Linns", "61 9 81037781");
        contractorRepository.save(contractor);

        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setPassword("123456");
        loginRequest.setEmail(contractor.getEmail());

        String token = contractorService.contractorLogin(loginRequest).getToken();

        JobVacancies jobVacancies = new JobVacancies("Teste", "Exemplo de um teste", 2000.00, "TI", contractor);

        jobRepository.save(jobVacancies);

        String json = """
                {
                "title": "Dev Junior",
                "description": "Dev Junior",
                "wage": 3200.00,
                "area": "Desenvolvedor"
                }
                """;

        mockMvc.perform(put("/job/update/" + jobVacancies.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldGetJobCandidates() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com", "", Role.CONTRACTOR, "123456", "Linns", "61 9 81037781");
        contractorRepository.save(contractor);

        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setPassword("123456");
        loginRequest.setEmail(contractor.getEmail());

        String token = contractorService.contractorLogin(loginRequest).getToken();

        JobVacancies jobVacancies = new JobVacancies("Teste", "Exemplo de um teste", 2000.00, "TI", contractor);
        JobVacancies jobVacancies2 = new JobVacancies("Teste2", "Exemplo de um teste2", 2500.00, "TI", contractor);
        JobVacancies jobVacancies3 = new JobVacancies("Teste3", "Exemplo de um teste3", 3000.00, "TI", contractor);
        jobRepository.save(jobVacancies);
        jobRepository.save(jobVacancies2);
        jobRepository.save(jobVacancies3);

        mockMvc.perform(get("/job/getcandidates")
                    .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print());
    }
}
