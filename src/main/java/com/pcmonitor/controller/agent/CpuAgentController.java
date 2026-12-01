package com.pcmonitor.controller.agent;

import com.pcmonitor.dto.CpuDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agent/cpu")
public class CpuAgentController {

    @PostMapping
    public void recebercpu(@RequestBody CpuDTO cpu) {

        System.out.println("Cpu recebida: " + cpu);
    }

}
