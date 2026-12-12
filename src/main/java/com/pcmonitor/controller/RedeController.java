package com.pcmonitor.controller;

import com.pcmonitor.dto.RedeDTO;
import com.pcmonitor.service.RedeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Monitoramento local")
@RestController
@RequestMapping("/pc/rede")
public class RedeController {

    private final RedeService service;

    public RedeController(RedeService service) {
        this.service = service;
    }

    @GetMapping
    public List<RedeDTO> consultarRede(){
        return service.consultarRede();
    }

}
