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

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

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
    void shouldCreateCandidate() throws Exception {

        String json = """
        {
            "name": "Icaro",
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
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("icaro@email.com"));

        mockMvc.perform(post("/candidate/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void shouldLogin() throws Exception {
        String json = """
        {
            "name": "Icaro",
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
                .andExpect(status().isOk()
                );
    }

    @Test
    @Transactional
    void sholdGetCandidate() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Candidate candidate = new Candidate(senha, "Ícaro Lins Gomes", "icaro@email.com",
                "", Role.CANDIDATE,"081.465.061-94",
                LocalDate.parse("2007-01-30"));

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
                .andExpect(jsonPath("$.name").value("Ícaro Lins Gomes"));
    }
}
