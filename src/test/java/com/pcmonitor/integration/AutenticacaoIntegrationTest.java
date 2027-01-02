package com.pcmonitor.integration;

import com.pcmonitor.controller.LoginRequest;
import com.pcmonitor.controller.LoginResponse;
import com.pcmonitor.security.LoginAttemptService;
import com.pcmonitor.service.MonitoramentoService;
import com.pcmonitor.service.TemperaturaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.MvcResult;

import static org.mockito.Mockito.mockConstruction;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AutenticacaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TemperaturaService temperaturaService;

    @MockitoBean
    private MonitoramentoService monitoramentoService;

    @Value("${app.security.user.username}")
    private String username;

    @Value("${app.security.user.password}")
    private String password;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LoginAttemptService loginAttemptService;

    @AfterEach
    void limparTentativas() {
        loginAttemptService.registrarSucesso(username);
    }

    @Test
    void deveRealizarLoginEAcessarEndpointProtegido() throws Exception {

        LoginRequest request = new LoginRequest(username, password);

        MvcResult resultadoLogin = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String respostaJson = resultadoLogin
                .getResponse()
                .getContentAsString();

        LoginResponse respostaLogin = objectMapper.readValue(
                respostaJson,
                LoginResponse.class
        );

        String token = respostaLogin.token();

        when(temperaturaService.buscarTemperaturaMaxima()).thenReturn(75.0);
        when(temperaturaService.buscarTemperaturaMedia()).thenReturn(60.0);

        mockMvc.perform(get("/pc/temperatura")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temperaturaMaxima").value(75.0))
                .andExpect(jsonPath("$.temperaturaMedia").value(60.0))
                .andExpect(jsonPath("$.unidade").value("°C"));
    }

    @Test
    void deveRetornar401QuandoSenhaForIncorreta() throws Exception {

        LoginRequest request = new LoginRequest(
                username,
                "senha-incorreta"
        );

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.token").doesNotExist());

    }

    @Test
    void deveRetornar429QuandoExcederTentativasDeLogin() throws Exception {

      LoginRequest request = new LoginRequest(
              username,
              "senha-incorreta"
      );

        for (int i = 0; i < 5; i++) {

            mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());

        }

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isTooManyRequests());

    }

}
