package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.ArmazenamentoDTO;
import com.pcmonitor.service.ComputadorService;
import com.pcmonitor.service.MonitoramentoArmazenamentoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Tag(name = "Comunicação Agent")
@RestController
@RequestMapping("/agent/armazenamento")
public class ArmazenamentoAgentController {

    private final ComputadorService computadorService;
    private final MonitoramentoArmazenamentoService monitoramentoArmazenamentoService;

    public ArmazenamentoAgentController(
            ComputadorService computadorService,
            MonitoramentoArmazenamentoService monitoramentoArmazenamentoService) {

        this.computadorService = computadorService;
        this.monitoramentoArmazenamentoService = monitoramentoArmazenamentoService;
    }

    @PostMapping
    public void receberArmazenamento(
            @RequestBody List<ArmazenamentoDTO> armazenamento) {

        if (armazenamento == null || armazenamento.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A lista de armazenamento não pode estar vazia."
            );
        }

        for (ArmazenamentoDTO disco : armazenamento) {
            if (disco == null || disco.identificador() == null
                    || disco.identificador().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Identificador do computador inválido."
                );
            }
        }

        String identificador = armazenamento.get(0).identificador();

        for (ArmazenamentoDTO disco : armazenamento) {
            if (!identificador.equals(disco.identificador())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Todos os volumes devem pertencer ao mesmo computador."
                );
            }
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        boolean pertenceUsuario = computadorService.possuiComputador(
                usuario,
                identificador
        );

        if (!pertenceUsuario) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Este computador não pertence ao usuário autenticado."
            );
        }

        monitoramentoArmazenamentoService.registrarArmazenamento(
                usuario,
                identificador,
                armazenamento
        );

        System.out.println("Armazenamento recebido: " + armazenamento);
    }
}