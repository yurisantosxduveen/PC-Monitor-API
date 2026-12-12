package com.pcmonitor.controller;

import com.pcmonitor.dto.HistoricoDTO;
import com.pcmonitor.service.HistoricoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Monitoramento local")
@RestController
@RequestMapping("/pc/historico")
public class HistoricoController {

    private final HistoricoService historicoService;

    public HistoricoController(HistoricoService historicoService) {
        this.historicoService = historicoService;
    }

    @GetMapping
    public List<HistoricoDTO> buscarHistorico() {
        return historicoService.buscarHistorico();
    }
}
