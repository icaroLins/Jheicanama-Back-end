package com.jheicanama.freelancer.controller;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.job.JobVacancies;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.repository.contractor.ContractorRepository;
import com.jheicanama.freelancer.repository.job.JobRepository;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class JobControllerTest {

    private static final String RAW_PASSWORD = "123456";
    private static final String VALID_JOB_JSON = """
            {
            "title": "Dev Junior",
            "description": "Dev Junior",
            "wage": 3200.00,
            "area": "Desenvolvedor"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ContractorRepository contractorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ContractorService contractorService;

    private String encodedPassword;

    @BeforeEach
    void setUp() {
        encodedPassword = passwordEncoder.encode(RAW_PASSWORD);
    }

    @Test
    @Transactional
    void shouldCreateJob() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");
        String token = contractorToken(contractor);

        mockMvc.perform(post("/job/create")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JOB_JSON))
                .andDo(print())
                .andExpect(status().isOk());

        assertEquals(1, jobRepository.count());
    }

    @Test
    @Transactional
    void shouldListJobs() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");
        String token = contractorToken(contractor);
        JobVacancies jobVacancies = createJobVacancy(contractor);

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
        Contractor contractor = createContractor("icarolins@email.com");
        String token = contractorToken(contractor);
        JobVacancies jobVacancies = createJobVacancy(contractor);

        mockMvc.perform(delete("/job/delete/" + jobVacancies.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldUpdateJob() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");
        String token = contractorToken(contractor);
        JobVacancies jobVacancies = createJobVacancy(contractor);

        mockMvc.perform(put("/job/update/" + jobVacancies.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JOB_JSON))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldGetJobCandidates() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");
        String token = contractorToken(contractor);

        jobRepository.save(new JobVacancies("Teste", "Exemplo de um teste", 2000.00, "TI", contractor));
        jobRepository.save(new JobVacancies("Teste2", "Exemplo de um teste2", 2500.00, "TI", contractor));
        jobRepository.save(new JobVacancies("Teste3", "Exemplo de um teste3", 3000.00, "TI", contractor));

        mockMvc.perform(get("/job/getcandidates")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldReturnExpectedErrorWhenDeletingJobThatDoesNotExist() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");
        String token = contractorToken(contractor);
        long jobId = 999L;

        ResultActions result = mockMvc.perform(delete("/job/delete/" + jobId)
                .header("Authorization", "Bearer " + token));

        assertBadRequestError(result, "Job not found", "/job/delete/" + jobId);
    }

    @Test
    @Transactional
    void shouldReturnExpectedErrorWhenDeletingJobFromAnotherContractor() throws Exception {
        Contractor jobOwner = createContractor("owner@email.com");
        Contractor otherContractor = createContractor("other@email.com");
        JobVacancies jobVacancies = createJobVacancy(jobOwner);
        String token = contractorToken(otherContractor);

        ResultActions result = mockMvc.perform(delete("/job/delete/" + jobVacancies.getId())
                .header("Authorization", "Bearer " + token));

        assertBadRequestError(result, "Contractor Id doesn't match", "/job/delete/" + jobVacancies.getId());
    }

    @Test
    @Transactional
    void shouldReturnExpectedErrorWhenUpdatingJobThatDoesNotExist() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");
        String token = contractorToken(contractor);
        long jobId = 999L;

        ResultActions result = mockMvc.perform(put("/job/update/" + jobId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JOB_JSON));

        assertBadRequestError(result, "Job not found", "/job/update/" + jobId);
    }

    @Test
    @Transactional
    void shouldReturnExpectedErrorWhenUpdatingJobFromAnotherContractor() throws Exception {
        Contractor jobOwner = createContractor("owner@email.com");
        Contractor otherContractor = createContractor("other@email.com");
        JobVacancies jobVacancies = createJobVacancy(jobOwner);
        String token = contractorToken(otherContractor);

        ResultActions result = mockMvc.perform(put("/job/update/" + jobVacancies.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JOB_JSON));

        assertBadRequestError(result, "You do not have permission to edit this job", "/job/update/" + jobVacancies.getId());
    }

    private Contractor createContractor(String email) {
        Contractor contractor = new Contractor(
                encodedPassword,
                "Icaro Lins",
                email,
                "",
                Role.CONTRACTOR,
                cnpjFromEmail(email),
                "Linns",
                "61 9 81037781"
        );

        return contractorRepository.save(contractor);
    }

    private JobVacancies createJobVacancy(Contractor contractor) {
        JobVacancies jobVacancies = new JobVacancies("Teste", "Exemplo de um teste", 2000.00, "TI", contractor);

        return jobRepository.save(jobVacancies);
    }

    private String contractorToken(Contractor contractor) {
        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setPassword(RAW_PASSWORD);
        loginRequest.setEmail(contractor.getEmail());

        return contractorService.contractorLogin(loginRequest).getToken();
    }

    private String cnpjFromEmail(String email) {
        return email.replace("@", "-").replace(".", "-");
    }

    private void assertBadRequestError(ResultActions result, String expectedMessage, String expectedPath) throws Exception {
        result.andExpect(status().isBadRequest())
                .andDo(print())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value(expectedMessage))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value(expectedPath));
    }
}
