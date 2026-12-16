package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.TemperaturaAgentDTO;
import com.pcmonitor.service.ComputadorService;
import com.pcmonitor.service.MonitoramentoTemperaturaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Comunicação Agent")
@RestController
@RequestMapping("/agent/temperatura")
public class TemperaturaAgentController {

    private final ComputadorService computadorService;
    private final MonitoramentoTemperaturaService monitoramentoTemperaturaService;

    public TemperaturaAgentController(ComputadorService computadorService, MonitoramentoTemperaturaService monitoramentoTemperaturaService) {
        this.computadorService = computadorService;
        this.monitoramentoTemperaturaService = monitoramentoTemperaturaService;
    }

    @PostMapping
    public void receberTemperatura(@RequestBody TemperaturaAgentDTO sistema) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        if (sistema.identificador() == null || sistema.identificador().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identificador inválido."
            );

        }

        boolean pertenceUsuario = computadorService.possuiComputador(
                usuario,
                sistema.identificador()
        );

        if (!pertenceUsuario) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Este computador não pertence ao usuário autenticado."
            );

        }

        monitoramentoTemperaturaService.salvarTemperatura(usuario, sistema);

    }

}
