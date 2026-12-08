package com.pcmonitor.service;

import com.pcmonitor.dto.RamDTO;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoramentoRamService {

    private final ConcurrentHashMap<String, ConcurrentHashMap<String, RamDTO>> monitoramentoRam =
            new ConcurrentHashMap<>();

    public void registrarRam(String usuario, RamDTO ram) {

        ConcurrentHashMap<String, RamDTO> computadores =
                monitoramentoRam.computeIfAbsent(
                        usuario,
                        chave -> new ConcurrentHashMap<>()
                );

        computadores.put(ram.identificador(), ram);

    }

    public RamDTO buscarRam(String usuario, String identificador) {
        ConcurrentHashMap<String, RamDTO> computadores = monitoramentoRam.get(usuario);

        if (computadores == null) {
            return null;
        }

        return computadores.get(identificador);
    }

}
