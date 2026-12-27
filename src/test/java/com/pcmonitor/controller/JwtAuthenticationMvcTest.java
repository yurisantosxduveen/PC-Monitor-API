package com.pcmonitor.controller;

import com.pcmonitor.config.SecurityConfig;
import com.pcmonitor.security.CustomAccessDeniedHandler;
import com.pcmonitor.security.CustomAuthenticationEntryPoint;
import com.pcmonitor.security.JwtService;
import com.pcmonitor.service.TemperaturaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

@Import({
        SecurityConfig.class,
        JwtService.class,
        CustomAccessDeniedHandler.class,
        CustomAuthenticationEntryPoint.class
})
@TestPropertySource(properties = {
        "app.security.admin.username=admin-test",
        "app.security.admin.password=admin-test-password",
        "app.security.user.username=user-test",
        "app.security.user.password=user-test-password",
        "jwt.secret=0123456789abcdef0123456789abcdef",
        "jwt.expiration=3600000"
})

@WebMvcTest(TemperaturaController.class)
public class JwtAuthenticationMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TemperaturaService service;

    @Test
    void deveRetornarStatus200QuandoJwtForValido() throws Exception {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "usuario-test",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        String token = jwtService.gerarToken(authentication);

        when(service.buscarTemperaturaMaxima()).thenReturn(75.0);
        when(service.buscarTemperaturaMedia()).thenReturn(60.0);

        mockMvc.perform(get("/pc/temperatura")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

    }
}
