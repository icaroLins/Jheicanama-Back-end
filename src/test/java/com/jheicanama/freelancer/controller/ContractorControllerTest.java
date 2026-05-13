package com.jheicanama.freelancer.controller;

import com.jheicanama.freelancer.dto.login.LoginRequest;
import com.jheicanama.freelancer.enums.Role;
import com.jheicanama.freelancer.model.user.Contractor;
import com.jheicanama.freelancer.repository.contractor.ContractorRepository;
import com.jheicanama.freelancer.service.user.ContractorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ContractorControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContractorService contractorService;

    @Autowired
    private ContractorRepository contractorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    void shouldCreateContractor() throws Exception {

        String json = """
        {
            "name": "Icaro",
            "email": "icaro@email.com",
            "password": "123456",
            "role": "CONTRACTOR",
            "cnpj": "123456",
            "empresa": "Linns",
            "telefone": "61 981037781"
       }
       """;

        mockMvc.perform(post("/contractor/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("icaro@email.com"));
    }

    @Test
    @Transactional
    void shouldNotCreateContractor() throws Exception {
        String json = """
        {
            "name": "Icaro",
            "email": "icaro@email.com",
            "password": "123456",
            "role": "CONTRACTOR",
            "cnpj": "123456",
            "empresa": "Linns",
            "telefone": "61 981037781"
       }
       """;

        mockMvc.perform(post("/contractor/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("icaro@email.com"));


        mockMvc.perform(post("/contractor/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    void sholdLoginContractor() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com", "", Role.CONTRACTOR, "123456", "Linns", "61 9 81037781");
        contractorRepository.save(contractor);

       String jsonLogin = """
               {
                    "email": "icarolins@email.com",
                    "password": "123456"
               }
               """;

       mockMvc.perform(post("/contractor/login")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(jsonLogin))
               .andDo(print())
               .andExpect(status().isOk());
    }

    @Test
    @Transactional
    void sholdGetContractor() throws Exception {
        String senha = passwordEncoder.encode("123456");

        Contractor contractor = new Contractor(senha, "Ícaro Lins", "icarolins@email.com", "", Role.CONTRACTOR, "123456", "Linns", "61 9 81037781");
        contractorRepository.save(contractor);

        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setPassword("123456");
        loginRequest.setEmail(contractor.getEmail());

        String token = contractorService.contractorLogin(loginRequest).getToken();

        mockMvc.perform(get("/contractor/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.email").value("icarolins@email.com"))
                .andExpect(jsonPath("$.name").value("Ícaro Lins"));
    }
}
