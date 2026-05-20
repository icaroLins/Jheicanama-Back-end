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
import com.jheicanama.freelancer.service.user.CandidateService;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CandidacyControllerTest {

    private static final String RAW_PASSWORD = "123456";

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
    void setup() {
        senha = passwordEncoder.encode(RAW_PASSWORD);
    }

    private Contractor createContractor() {
        return createContractor("icarolins@email.com", "123456");
    }

    private Candidate createCandidate() {
        Candidate candidate = new Candidate(
                senha,
                "Icaro Lins Gomes",
                "icaro@email.com",
                "",
                Role.CANDIDATE,
                "081.465.061-94",
                LocalDate.parse("2007-01-30")
        );

        return candidateRepository.save(candidate);
    }

    private JobVacancies createJobVacancies(Contractor contractor) {
        JobVacancies jobVacancies = new JobVacancies("Teste", "Exemplo de um teste",
                2000.00, "TI", contractor);

        return jobRepository.save(jobVacancies);
    }

    private String candidateToken(Candidate candidate) {
        LoginRequest request = new LoginRequest();

        request.setEmail(candidate.getEmail());
        request.setPassword(RAW_PASSWORD);

        return candidateService.login(request).getToken();
    }

    private String contractorToken(Contractor contractor) {
        LoginRequest request = new LoginRequest();

        request.setEmail(contractor.getEmail());
        request.setPassword(RAW_PASSWORD);

        return contractorService.contractorLogin(request).getToken();
    }

    private Candidacy createCandidacy(Candidate candidate, JobVacancies jobVacancies) {
        Candidacy candidacy = new Candidacy(candidate, jobVacancies);

        return candidacyRepository.save(candidacy);
    }

    private Contractor createContractor(String email, String cnpj) {
        Contractor contractor = new Contractor(
                senha,
                "Icaro Lins",
                email,
                "",
                Role.CONTRACTOR,
                cnpj,
                "Linns",
                "61 9 81037781"
        );

        return contractorRepository.save(contractor);
    }

    private void assertErrorResponse(
            ResultActions result,
            int expectedStatus,
            String expectedError,
            String expectedMessage,
            String expectedPath
    ) throws Exception {
        result.andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value(expectedMessage))
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.error").value(expectedError))
                .andExpect(jsonPath("$.path").value(expectedPath))
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldCreateCandidacySuccessfully() throws Exception {
        Contractor contractor = createContractor();
        Candidate candidate = createCandidate();
        JobVacancies jobVacancies = createJobVacancies(contractor);
        String token = candidateToken(candidate);

        mockMvc.perform(post("/candidacy/candidatar/" + jobVacancies.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldListCandidacyCandidate() throws Exception {
        Contractor contractor = createContractor();
        Candidate candidate = createCandidate();
        JobVacancies jobVacancies = createJobVacancies(contractor);
        JobVacancies jobVacancies2 = new JobVacancies("Teste2", "Exemplo de um teste2",
                3000.00, "TI", contractor);

        jobRepository.save(jobVacancies2);

        Candidacy candidacy = createCandidacy(candidate, jobVacancies);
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
        JobVacancies jobVacancies2 = new JobVacancies("Teste2", "Exemplo de um teste2",
                3000.00, "TI", contractor);

        jobRepository.save(jobVacancies2);

        createCandidacy(candidate, jobVacancies);
        createCandidacy(candidate, jobVacancies2);

        String token = contractorToken(contractor);

        mockMvc.perform(get("/candidacy/vaga/" + jobVacancies.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobTitle").value("Teste"))
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldAcceptCandidacy() throws Exception {
        Contractor contractor = createContractor();
        Candidate candidate = createCandidate();
        JobVacancies jobVacancies = createJobVacancies(contractor);
        Candidacy candidacy = createCandidacy(candidate, jobVacancies);
        String token = contractorToken(contractor);

        mockMvc.perform(put("/candidacy/aceitar/" + candidacy.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldRecuseCandidacy() throws Exception {
        Contractor contractor = createContractor();
        Candidate candidate = createCandidate();
        JobVacancies jobVacancies = createJobVacancies(contractor);
        Candidacy candidacy = createCandidacy(candidate, jobVacancies);
        String token = contractorToken(contractor);

        mockMvc.perform(put("/candidacy/recusar/" + candidacy.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andDo(print());
    }

    @Test
    @Transactional
    void shouldThrowExceptionWhenCandidateIsNotFound() throws Exception {
        Contractor contractor = createContractor();
        JobVacancies jobVacancies = createJobVacancies(contractor);
        String token = contractorToken(contractor);

        ResultActions result = mockMvc.perform(post("/candidacy/candidatar/" + jobVacancies.getId())
                .header("Authorization", "Bearer " + token));

        assertErrorResponse(
                result,
                404,
                "Not Found",
                "Usuario nao encontrado",
                "/candidacy/candidatar/" + jobVacancies.getId()
        );
    }

    @Test
    @Transactional
    void shouldThrowExceptionWhenJobIsNotFoundOnApply() throws Exception {
        Candidate candidate = createCandidate();
        String token = candidateToken(candidate);
        long jobId = 999L;

        ResultActions result = mockMvc.perform(post("/candidacy/candidatar/" + jobId)
                .header("Authorization", "Bearer " + token));

        assertErrorResponse(result, 404, "Not Found", "Vaga nao encontrada", "/candidacy/candidatar/" + jobId);
    }

    @Test
    @Transactional
    void shouldThrowExceptionWhenCandidateAlreadyApplied() throws Exception {
        Contractor contractor = createContractor();
        Candidate candidate = createCandidate();
        JobVacancies jobVacancies = createJobVacancies(contractor);
        String token = candidateToken(candidate);

        createCandidacy(candidate, jobVacancies);

        ResultActions result = mockMvc.perform(post("/candidacy/candidatar/" + jobVacancies.getId())
                .header("Authorization", "Bearer " + token));

        assertErrorResponse(
                result,
                409,
                "Conflict",
                "Voce ja se candidatou nessa vaga",
                "/candidacy/candidatar/" + jobVacancies.getId()
        );
    }

    @Test
    @Transactional
    void shouldThrowExceptionWhenJobIsNotFoundOnListByJob() throws Exception {
        Contractor contractor = createContractor();
        String token = contractorToken(contractor);
        long jobId = 999L;

        ResultActions result = mockMvc.perform(get("/candidacy/vaga/" + jobId)
                .header("Authorization", "Bearer " + token));

        assertErrorResponse(result, 404, "Not Found", "Vaga nao encontrada", "/candidacy/vaga/" + jobId);
    }

    @Test
    @Transactional
    void shouldThrowExceptionWhenCandidacyIsNotFoundOnAccept() throws Exception {
        Contractor contractor = createContractor();
        String token = contractorToken(contractor);
        long candidacyId = 999L;

        ResultActions result = mockMvc.perform(put("/candidacy/aceitar/" + candidacyId)
                .header("Authorization", "Bearer " + token));

        assertErrorResponse(result, 404, "Not Found", "Candidatura nao encontrada", "/candidacy/aceitar/" + candidacyId);
    }

    @Test
    @Transactional
    void shouldThrowExceptionWhenContractorCannotChangeCandidacyFromAnotherJob() throws Exception {
        Contractor jobOwner = createContractor("owner@email.com", "111111");
        Contractor otherContractor = createContractor("other@email.com", "222222");
        Candidate candidate = createCandidate();
        JobVacancies jobVacancies = createJobVacancies(jobOwner);
        Candidacy candidacy = createCandidacy(candidate, jobVacancies);
        String token = contractorToken(otherContractor);

        ResultActions result = mockMvc.perform(put("/candidacy/aceitar/" + candidacy.getId())
                .header("Authorization", "Bearer " + token));

        assertErrorResponse(
                result,
                401,
                "Unauthorized",
                "Voce nao pode alterar candidatos nessa vaga",
                "/candidacy/aceitar/" + candidacy.getId()
        );
    }

    @Test
    @Transactional
    void shouldThrowExceptionWhenCandidacyWasAlreadyProcessed() throws Exception {
        Contractor contractor = createContractor();
        Candidate candidate = createCandidate();
        JobVacancies jobVacancies = createJobVacancies(contractor);
        Candidacy candidacy = createCandidacy(candidate, jobVacancies);
        String token = contractorToken(contractor);

        mockMvc.perform(put("/candidacy/aceitar/" + candidacy.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print());

        ResultActions result = mockMvc.perform(put("/candidacy/recusar/" + candidacy.getId())
                .header("Authorization", "Bearer " + token));

        assertErrorResponse(
                result,
                409,
                "Conflict",
                "Candidatura ja foi processada",
                "/candidacy/recusar/" + candidacy.getId()
        );
    }
}
