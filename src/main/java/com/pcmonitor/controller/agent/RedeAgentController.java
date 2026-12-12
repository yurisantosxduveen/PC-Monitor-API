package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.RedeDTO;
import com.pcmonitor.service.ComputadorService;
import com.pcmonitor.service.MonitoramentoRedeService;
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
@RequestMapping("/agent/rede")
public class RedeAgentController {

    private final ComputadorService computadorService;
    private final MonitoramentoRedeService monitoramentoRedeService;

    public RedeAgentController(ComputadorService computadorService, MonitoramentoRedeService monitoramentoRedeService) {
        this.computadorService = computadorService;
        this.monitoramentoRedeService = monitoramentoRedeService;
    }

    @PostMapping
    public void receberRede(@RequestBody List<RedeDTO> rede) {

        if (rede == null || rede.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A lista de interfaces de rede não pode estar vazia."
            );
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        for (RedeDTO interfaceRede : rede) {
            if (interfaceRede == null || interfaceRede.identificador() == null || interfaceRede.identificador().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Identificador do computador inválido."
                );
            }
        }

        String identificador = rede.get(0).identificador();

        for (RedeDTO interfaceRede : rede) {
            if (!identificador.equals(interfaceRede.identificador())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Todas as interfaces de rede devem pertencer ao mesmo computador."
                );
            }
        }

        String usuario = authentication.getName();

        boolean pertenceUsuario = computadorService.possuiComputador(
                usuario,
                identificador
        );

        if (!pertenceUsuario) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Este computador não pertence ao usuário autenticado");
        }

        monitoramentoRedeService.registrarRede(usuario, identificador, rede);

        System.out.println("Rede recebida: " + rede);
    }
}
