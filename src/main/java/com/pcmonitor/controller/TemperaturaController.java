package com.pcmonitor.controller;

import com.pcmonitor.dto.TemperaturaDTO;
import com.pcmonitor.service.TemperaturaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Monitoramento local")
@RestController
@RequestMapping("/pc/temperatura")
public class TemperaturaController {

    private final TemperaturaService service;

    public TemperaturaController(TemperaturaService service) {
        this.service = service;
    }

    @GetMapping
    public TemperaturaDTO consultarTemperatura() {

       double maxima = service.buscarTemperaturaMaxima();
       double media = service.buscarTemperaturaMedia();

       return new TemperaturaDTO(
               maxima,
               media,
               "°C",
               true
       );

    }

}
