package com.pcmonitor.service;

import com.pcmonitor.dto.CpuDTO;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoramentoCpuService {

    private final ConcurrentHashMap<String, ConcurrentHashMap<String, CpuDTO>> monitoramentoCpu =
            new ConcurrentHashMap<>();

    public void registrarCpu(String usuario, CpuDTO cpu) {

        ConcurrentHashMap<String, CpuDTO> computadores =
                monitoramentoCpu.computeIfAbsent(
                        usuario,
                        chave -> new ConcurrentHashMap<>()
                );

        computadores.put(cpu.identificador(), cpu);
    }

    public CpuDTO buscarCpu(String usuario, String identificador) {

        ConcurrentHashMap<String, CpuDTO> computadores = monitoramentoCpu.get(usuario);

        if (computadores == null) {
            return null;
        }

        return computadores.get(identificador);
    }



}
