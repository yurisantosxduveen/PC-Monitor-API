package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.CpuDTO;
import com.pcmonitor.service.ComputadorService;
import com.pcmonitor.service.MonitoramentoCpuService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Comunicação Agent")
@RestController
@RequestMapping("/agent/cpu")
public class CpuAgentController {

    private final ComputadorService computadorService;
    private final MonitoramentoCpuService monitoramentoCpuService;

    public CpuAgentController(ComputadorService computadorService, MonitoramentoCpuService monitoramentoCpuService) {
        this.computadorService = computadorService;
        this.monitoramentoCpuService = monitoramentoCpuService;
    }


    @PostMapping
    public void recebercpu(@RequestBody CpuDTO cpu) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        boolean pertenceAoUsuario =
                computadorService.possuiComputador(
                        usuario,
                        cpu.identificador()
                );

        if (!pertenceAoUsuario) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Este computador não pertence ao usuário autenticado."
            );
        }

        monitoramentoCpuService.registrarCpu(usuario, cpu);

        System.out.println("Cpu recebida: " + cpu);
    }

}
