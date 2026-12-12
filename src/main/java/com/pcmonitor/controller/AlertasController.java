package com.pcmonitor.controller;

import com.pcmonitor.dto.AlertaDTO;
import com.pcmonitor.service.AlertasService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Administração")
@RestController
@RequestMapping("/pc/Alertas")
public class AlertasController {

    private final AlertasService alertasService;

    public AlertasController(AlertasService alertasService) {
        this.alertasService = alertasService;
    }

    @GetMapping
    public List<AlertaDTO> ConsultarAlertas() {
        return alertasService.buscarAlertas();
    }

}
