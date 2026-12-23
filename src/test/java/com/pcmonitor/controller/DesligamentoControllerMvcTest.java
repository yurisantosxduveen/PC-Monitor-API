package com.pcmonitor.controller;

import com.pcmonitor.config.SecurityConfig;
import com.pcmonitor.security.CustomAccessDeniedHandler;
import com.pcmonitor.security.CustomAuthenticationEntryPoint;
import com.pcmonitor.service.DesligamentoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DesligamentoController.class)
@Import({
        SecurityConfig.class,
        CustomAccessDeniedHandler.class,
        CustomAuthenticationEntryPoint.class
})
@TestPropertySource(properties = {
        "app.security.admin.username=admin-test",
        "app.security.admin.password=admin-test-password",
        "app.security.user.username=user-test",
        "app.security.user.password=user-test-password",
        "jwt.secret=0123456789abcdef0123456789abcdef"
})
public class DesligamentoControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DesligamentoService service;

    @Test
    void deveRetornarStatus401QuandoNaoAutenticado() throws Exception {

        mockMvc.perform(post("/pc/desligar")
                .param("confirmar", "true"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);

    }

    @Test
    @WithMockUser(username = "usuario", roles = {"USER"})
    void deveRetornarStatus403QuandoRolesUser() throws Exception {

        mockMvc.perform(post("/pc/desligar")
                .param("confirmar", "true"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void devePermitirDesligamentoQuandoUsuarioForAdmin() throws Exception {

        mockMvc.perform(post("/pc/desligar")
                .param("confirmar", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                .value("Computador será desligado em 60 segundos."));

        verify(service).desligarComputador();

    }


}
