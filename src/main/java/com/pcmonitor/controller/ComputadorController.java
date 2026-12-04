
package com.pcmonitor.controller;

import com.pcmonitor.dto.ComputadorDTO;
import com.pcmonitor.dto.CpuDTO;
import com.pcmonitor.service.ComputadorService;
import com.pcmonitor.service.MonitoramentoCpuService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pc/computadores")
public class ComputadorController {

    private final ComputadorService computadorService;
    private  final MonitoramentoCpuService monitoramentoCpuService;

    public ComputadorController(ComputadorService computadorService, MonitoramentoCpuService monitoramentoCpuService) {
        this.computadorService = computadorService;
        this.monitoramentoCpuService = monitoramentoCpuService;
    }

    @GetMapping
    public List<ComputadorDTO> listarComputadores() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        return computadorService.buscarComputadores(usuario);
    }

    @DeleteMapping("/{identificador}")
    public ResponseEntity<String> removerComputador(
            @PathVariable String identificador) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        boolean removido = computadorService.removerComputador(
                usuario,
                identificador
        );

        if (!removido) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok("Computador removido com sucesso!");
    }

    @GetMapping("/{identificador}/cpu")
    public ResponseEntity<CpuDTO> buscarCpu(
            @PathVariable String identificador) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        if (!computadorService.possuiComputador(usuario, identificador)) {
            return ResponseEntity.notFound().build();
        }

        CpuDTO cpu = monitoramentoCpuService.buscarCpu(
                usuario,
                identificador
        );

        if (cpu == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(cpu);
    }


}
