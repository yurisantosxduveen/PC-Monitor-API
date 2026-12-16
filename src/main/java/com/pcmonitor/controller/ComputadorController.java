
package com.pcmonitor.controller;

import com.pcmonitor.dto.*;
import com.pcmonitor.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Tag(name = "Computadores")
@RestController
@RequestMapping("/pc/computadores")
public class ComputadorController {

    private final ComputadorService computadorService;
    private  final MonitoramentoCpuService monitoramentoCpuService;
    private final MonitoramentoRamService monitoramentoRamService;
    private final MonitoramentoArmazenamentoService monitoramentoArmazenamentoService;
    private final MonitoramentoRedeService monitoramentoRedeService;
    private final MonitoramentoTemperaturaService monitoramentoTemperaturaService;

    public ComputadorController(
            ComputadorService computadorService,
            MonitoramentoCpuService monitoramentoCpuService,
            MonitoramentoRamService monitoramentoRamService,
            MonitoramentoArmazenamentoService monitoramentoArmazenamentoService,
            MonitoramentoRedeService monitoramentoRedeService,
            MonitoramentoTemperaturaService monitoramentoTemperaturaService) {

        this.computadorService = computadorService;
        this.monitoramentoCpuService = monitoramentoCpuService;
        this.monitoramentoRamService = monitoramentoRamService;
        this.monitoramentoArmazenamentoService = monitoramentoArmazenamentoService;
        this.monitoramentoRedeService = monitoramentoRedeService;
        this.monitoramentoTemperaturaService = monitoramentoTemperaturaService;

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

    @GetMapping("/{identificador}/rede")
    public ResponseEntity<List<RedeDTO>> buscarRede(
            @PathVariable String identificador) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        if (!computadorService.possuiComputador(usuario, identificador)) {
            return ResponseEntity.notFound().build();
        }

        List<RedeDTO> rede =
                monitoramentoRedeService.buscarRede(usuario, identificador);

        if (rede == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(rede);

    }

    @GetMapping("/{identificador}/temperatura")
    public ResponseEntity<TemperaturaAgentDTO> buscarTemperatura(@PathVariable String identificador) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String usuario = authentication.getName();

        boolean pertenceUsuario = computadorService.possuiComputador(
                usuario,
                identificador
        );

        if (!pertenceUsuario) {
            return ResponseEntity.notFound().build();
        }

        TemperaturaAgentDTO temperatura = monitoramentoTemperaturaService.buscarTemperatura(usuario, identificador);

        if (temperatura == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(temperatura);

    }

}
