package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.SistemaOperacionalDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agent/sistema-operacional")
public class SistemaOperacionalAgentController {

    @PostMapping
    public void receberSistemaOperacional(@RequestBody SistemaOperacionalDTO sistema) {
        System.out.println("Sistema Operacional: " + sistema);
    }
}
