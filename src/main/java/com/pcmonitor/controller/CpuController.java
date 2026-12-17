package com.pcmonitor.controller;

import com.pcmonitor.dto.CpuDTO;
import com.pcmonitor.service.CpuService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Monitoramento local")
@RestController
public class CpuController {

    private final CpuService service;

    public CpuController(CpuService service) {
        this.service = service;
    }

    @GetMapping("/pc/cpu")
    public CpuDTO buscarCpu(){
        return service.buscarInformacoesCpu();
    }

}
