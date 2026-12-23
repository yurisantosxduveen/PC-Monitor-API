package com.pcmonitor.controller;

import com.pcmonitor.service.TemperaturaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TemperaturaController.class)
public class TemperaturaControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TemperaturaService service;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void deveRetornarTemperaturaComStatus200() throws Exception {

        when(service.buscarTemperaturaMaxima()).thenReturn(75.0);
        when(service.buscarTemperaturaMedia()).thenReturn(60.0);

        mockMvc.perform(get("/pc/temperatura"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temperaturaMaxima").value(75.0))
                .andExpect(jsonPath("$.temperaturaMedia").value(60.0))
                .andExpect(jsonPath("$.unidade").value("°C"));

    }

    @Test
    void deveRetornarStatus401QuandoNaoAutenticado() throws Exception {

        mockMvc.perform(get("/pc/temperatura"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);

    }

    @Test
    @WithMockUser(username = "usuario", roles = {"USER"})
    void devePermitirAcessoParaUsuarioComRoleUser() throws Exception {

        when(service.buscarTemperaturaMaxima()).thenReturn(75.0);
        when(service.buscarTemperaturaMedia()).thenReturn(60.0);

        mockMvc.perform(get("/pc/temperatura"))
                .andExpect(status().isOk());

    }


}
