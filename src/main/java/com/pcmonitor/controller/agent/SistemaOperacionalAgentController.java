package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.ComputadorDTO;
import com.pcmonitor.dto.SistemaOperacionalDTO;
import com.pcmonitor.service.ComputadorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Tag(name = "Comunicação Agent")
@RestController
@RequestMapping("/agent/sistema-operacional")
public class SistemaOperacionalAgentController {

    private final ComputadorService computadorService;

    public SistemaOperacionalAgentController(ComputadorService computadorService) {
        this.computadorService = computadorService;
    }

    @PostMapping
    public void receberSistemaOperacional(@RequestBody SistemaOperacionalDTO sistema) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        ComputadorDTO computador = new ComputadorDTO(
                sistema.identificador(),
                sistema.nomeComputador(),
                sistema.nome()
        );

        computadorService.registrarComputador(usuario, computador);

        System.out.println("Usuário autenticado: " + usuario);
        System.out.println("Usuário Operacional: " + computador);

    }
}
