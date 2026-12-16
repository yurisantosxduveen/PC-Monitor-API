package com.pcmonitor.service;

import com.pcmonitor.dto.TemperaturaAgentDTO;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoramentoTemperaturaService {

    private final Map<String, Map<String, TemperaturaAgentDTO>> temperaturas = new ConcurrentHashMap<>();

    public void salvarTemperatura(String usuario, TemperaturaAgentDTO dto) {

        Map<String, TemperaturaAgentDTO> computadores =
                temperaturas.computeIfAbsent(usuario, u -> new ConcurrentHashMap<>());

        computadores.put(dto.identificador(), dto);

    }

    public TemperaturaAgentDTO buscarTemperatura(String usuario, String identificador) {

        Map<String, TemperaturaAgentDTO> computadores = temperaturas.get(usuario);

        if (computadores == null) {
            return null;
        }

        return computadores.get(identificador);

    }
}
