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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
    void shouldCreateContractorSuccessfully() throws Exception {
        String json = contractorJson("Icaro", "icaro@email.com", "12.345.678/0001-90");

        mockMvc.perform(post("/contractor/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("icaro@email.com"))
                .andExpect(jsonPath("$.name").value("Icaro"))
                .andExpect(jsonPath("$.cnpj").value("12345678000190"))
                .andExpect(jsonPath("$.empresa").value("Linns"))
                .andExpect(jsonPath("$.telefone").value("61 981037781"));
    }

    @Test
    @Transactional
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {
        String firstContractorJson = contractorJson("Icaro", "icaro@email.com", "12.345.678/0001-90");
        String duplicatedEmailJson = contractorJson("Maria", "icaro@email.com", "98.765.432/0001-10");

        mockMvc.perform(post("/contractor/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstContractorJson))
                .andExpect(status().isOk());

        mockMvc.perform(post("/contractor/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatedEmailJson))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email ja cadastrado!"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/contractor/create"));
    }

    @Test
    @Transactional
    void shouldReturnBadRequestWhenRequiredFieldIsMissing() throws Exception {
        String json = """
        {
            "name": "",
            "email": "icaro@email.com",
            "password": "123456",
            "role": "CONTRACTOR",
            "cnpj": "12.345.678/0001-90",
            "empresa": "Linns",
            "telefone": "61 981037781"
        }
        """;

        mockMvc.perform(post("/contractor/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("name: Nome é obrigatório"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/contractor/create"));
    }

    @Test
    @Transactional
    void shouldLoginContractorSuccessfully() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");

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
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(contractor.getId()))
                .andExpect(jsonPath("$.email").value("icarolins@email.com"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @Transactional
    void shouldReturnUnauthorizedWhenLoginEmailDoesNotExist() throws Exception {
        String jsonLogin = """
        {
            "email": "notfound@email.com",
            "password": "123456"
        }
        """;

        mockMvc.perform(post("/contractor/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonLogin))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou Senha invalido"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/contractor/login"));
    }

    @Test
    @Transactional
    void shouldReturnUnauthorizedWhenLoginPasswordIsInvalid() throws Exception {
        createContractor("icarolins@email.com");

        String jsonLogin = """
        {
            "email": "icarolins@email.com",
            "password": "wrong-password"
        }
        """;

        mockMvc.perform(post("/contractor/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonLogin))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou Senha invalido"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/contractor/login"));
    }

    @Test
    @Transactional
    void shouldGetContractor() throws Exception {
        Contractor contractor = createContractor("icarolins@email.com");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setPassword("123456");
        loginRequest.setEmail(contractor.getEmail());

        String token = contractorService.contractorLogin(loginRequest).getToken();

        mockMvc.perform(get("/contractor/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.email").value("icarolins@email.com"))
                .andExpect(jsonPath("$.name").value("Icaro Lins"));
    }

    private Contractor createContractor(String email) {
        String password = passwordEncoder.encode("123456");
        Contractor contractor = new Contractor(
                password,
                "Icaro Lins",
                email,
                "",
                Role.CONTRACTOR,
                "123456",
                "Linns",
                "61 9 81037781"
        );

        return contractorRepository.save(contractor);
    }

    private String contractorJson(String name, String email, String cnpj) {
        return """
        {
            "name": "%s",
            "email": "%s",
            "password": "123456",
            "role": "CONTRACTOR",
            "cnpj": "%s",
            "empresa": "Linns",
            "telefone": "61 981037781"
        }
        """.formatted(name, email, cnpj);
    }
}
