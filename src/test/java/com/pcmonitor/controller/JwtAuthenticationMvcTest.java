package com.pcmonitor.controller;

import com.pcmonitor.config.SecurityConfig;
import com.pcmonitor.security.CustomAccessDeniedHandler;
import com.pcmonitor.security.CustomAuthenticationEntryPoint;
import com.pcmonitor.security.JwtService;
import com.pcmonitor.service.DesligamentoService;
import com.pcmonitor.service.TemperaturaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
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

@WebMvcTest({
            TemperaturaController.class,
            DesligamentoController.class
})
public class JwtAuthenticationMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TemperaturaService service;

    @Autowired
    private JwtEncoder jwtEncoder;

    @MockitoBean
    private DesligamentoService desligamentoService;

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

    @Test
    void deveRetornarStatus401QuandoJwtForInvalido() throws Exception {

        String tokenInvalido = "token-invalido";

        mockMvc.perform(get("/pc/temperatura")
                .header("Authorization", "Bearer " + tokenInvalido))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);


    }

    @Test
    void deveRetornarStatus401QuandoJwtForExpirado() throws Exception {

        Instant agora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("pc-monitor-api")
                .subject("usuario-test")
                .claim("roles", List.of("ROLE_USER"))
                .issuedAt(agora.minusSeconds(7200))
                .expiresAt(agora.minusSeconds(3600))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        mockMvc.perform(get("/pc/temperatura")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);

    }

    @Test
    void deveRetornarStatus401QuandoAssinaturaInvalida() throws Exception {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "usuario-test",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        String tokenValido = jwtService.gerarToken(authentication);

        String[] partes = tokenValido.split("\\.");

        String assinatura = partes[2];

        String novoInicio = assinatura.startsWith("A") ? "B" : "A";

        partes[2] = novoInicio + assinatura.substring(1);

        String tokenInvalido = String.join(".", partes);

        mockMvc.perform(get("/pc/temperatura")
                .header("Authorization", "Bearer " + tokenInvalido))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    void deveRetornar403QuandoJwtNaoTiverPermissaoAdmin() throws Exception {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "usuario-test",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        String token = jwtService.gerarToken(authentication);

        mockMvc.perform(post("/pc/desligar")
                .param("confirmar" , "true")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());


        verifyNoInteractions(desligamentoService);
    }

    @Test
    void deveRetornar200QuandoJwtTiverPermissaoAdmin() throws Exception {

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                "usuario-test",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        String token = jwtService.gerarToken(authentication);

        mockMvc.perform(post("/pc/desligar")
                .param("confirmar" , "true")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());


        verify(desligamentoService).desligarComputador();

    }


}
