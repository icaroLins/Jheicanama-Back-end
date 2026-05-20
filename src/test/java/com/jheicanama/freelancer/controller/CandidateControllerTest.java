package com.jheicanama.freelancer.controller;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.user.Candidate;
import com.jheicanama.freelancer.repository.candidate.CandidateRepository;
import com.jheicanama.freelancer.service.user.CandidateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CandidateControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    void shouldCreateCandidateSuccessfully() throws Exception {
        String json = candidateJson("Icaro", "icaro@email.com", "081.465.061-94");

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("icaro@email.com"))
                .andExpect(jsonPath("$.name").value("Icaro"))
                .andExpect(jsonPath("$.cpf").value("08146506194"));
    }

    @Test
    @Transactional
    void shouldReturnConflictWhenCpfAlreadyExists() throws Exception {
        String firstCandidateJson = candidateJson("Icaro", "icaro@email.com", "081.465.061-94");
        String duplicatedCpfJson = candidateJson("Maria", "maria@email.com", "081.465.061-94");

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstCandidateJson))
                .andExpect(status().isOk());

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatedCpfJson))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("CPF ja cadastrado!"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/candidate/create"));
    }

    @Test
    @Transactional
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {
        String firstCandidateJson = candidateJson("Icaro", "icaro@email.com", "081.465.061-94");
        String duplicatedEmailJson = candidateJson("Maria", "icaro@email.com", "529.982.247-25");

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstCandidateJson))
                .andExpect(status().isOk());

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatedEmailJson))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email ja cadastrado!"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/candidate/create"));
    }

    @Test
    @Transactional
    void shouldReturnBadRequestWhenCpfIsInvalid() throws Exception {
        String json = candidateJson("Icaro", "icaro@email.com", "12345678900");

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("CPF invalido!"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/candidate/create"));
    }

    @Test
    @Transactional
    void shouldReturnBadRequestWhenRequiredFieldIsMissing() throws Exception {
        String json = """
        {
            "name": "",
            "email": "icaro@email.com",
            "password": "123456",
            "role": "CANDIDATE",
            "cpf": "081.465.061-94",
            "dataNacimento": "2007-01-30"
        }
        """;

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("name: Nome é obrigatório"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/candidate/create"));
    }

    @Test
    @Transactional
    void shouldLogin() throws Exception {
        String json = candidateJson("Icaro", "icaro@email.com", "081.465.061-94");

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("icaro@email.com"));

        String jsonLogin = """
        {
            "email": "icaro@email.com",
            "password": "123456"
        }
        """;

        mockMvc.perform(post("/candidate/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonLogin))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @Transactional
    void shouldGetCandidate() throws Exception {
        String password = passwordEncoder.encode("123456");

        Candidate candidate = new Candidate(
                password,
                "Icaro Lins Gomes",
                "icaro@email.com",
                "",
                Role.CANDIDATE,
                "081.465.061-94",
                LocalDate.parse("2007-01-30")
        );

        candidateRepository.save(candidate);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(candidate.getEmail());
        loginRequest.setPassword("123456");

        String token = candidateService.login(loginRequest).getToken();

        mockMvc.perform(get("/candidate/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.email").value("icaro@email.com"))
                .andExpect(jsonPath("$.name").value("Icaro Lins Gomes"));
    }

    private String candidateJson(String name, String email, String cpf) {
        return """
        {
            "name": "%s",
            "email": "%s",
            "password": "123456",
            "role": "CANDIDATE",
            "cpf": "%s",
            "dataNacimento": "2007-01-30"
        }
        """.formatted(name, email, cpf);
    }
}
