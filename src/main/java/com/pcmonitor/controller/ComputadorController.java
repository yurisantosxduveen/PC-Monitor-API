
package com.pcmonitor.controller;

import com.pcmonitor.dto.ArmazenamentoDTO;
import com.pcmonitor.dto.ComputadorDTO;
import com.pcmonitor.dto.CpuDTO;
import com.pcmonitor.dto.RamDTO;
import com.pcmonitor.service.ComputadorService;
import com.pcmonitor.service.MonitoramentoArmazenamentoService;
import com.pcmonitor.service.MonitoramentoCpuService;
import com.pcmonitor.service.MonitoramentoRamService;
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
    private final MonitoramentoRamService monitoramentoRamService;
    private final MonitoramentoArmazenamentoService monitoramentoArmazenamentoService;

    public ComputadorController(ComputadorService computadorService, MonitoramentoCpuService monitoramentoCpuService, MonitoramentoRamService monitoramentoRamService, MonitoramentoArmazenamentoService monitoramentoArmazenamentoService) {
        this.computadorService = computadorService;
        this.monitoramentoCpuService = monitoramentoCpuService;
        this.monitoramentoRamService = monitoramentoRamService;
        this.monitoramentoArmazenamentoService = monitoramentoArmazenamentoService;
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

    @GetMapping("/{identificador}/ram")
    public ResponseEntity<RamDTO> buscarRam(
            @PathVariable String identificador) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        if (!computadorService.possuiComputador(usuario, identificador)) {
            return ResponseEntity.notFound().build();
        }

        RamDTO ram = monitoramentoRamService.buscarRam(
                usuario,
                identificador
        );

        if (ram == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ram);
    }

    @GetMapping("/{identificador}/armazenamento")
    public ResponseEntity<List<ArmazenamentoDTO>> buscarArmazenamento(
            @PathVariable String identificador) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        if (!computadorService.possuiComputador(usuario, identificador)) {
            return ResponseEntity.notFound().build();
        }

        List<ArmazenamentoDTO> armazenamento =
                monitoramentoArmazenamentoService.buscarArmazenamento(
                        usuario,
                        identificador
                );

        if (armazenamento == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(armazenamento);
    }

}
