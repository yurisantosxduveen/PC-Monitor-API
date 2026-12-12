package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.RamDTO;
import com.pcmonitor.service.ComputadorService;
import com.pcmonitor.service.MonitoramentoRamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Comunicação Agent")
@RestController
@RequestMapping("/agent/ram")
public class RamAgentController {

    private final ComputadorService computadorService;
    private final MonitoramentoRamService monitoramentoRamService;

    public  RamAgentController(ComputadorService computadorService, MonitoramentoRamService monitoramentoRamService) {
        this.computadorService = computadorService;
        this.monitoramentoRamService = monitoramentoRamService;
    }

    @PostMapping
    public void receberRam(@RequestBody RamDTO ram) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        boolean pertenceAoUsuario = computadorService.possuiComputador(
                usuario,
                ram.identificador()
        );

        if (!pertenceAoUsuario) {

            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Este computador não pertence ao usuário autenticado. ");

        }

        monitoramentoRamService.registrarRam(usuario, ram);

        System.out.println("RAM recebida: " + ram);
    }
}
