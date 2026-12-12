package com.pcmonitor.service;

import com.pcmonitor.dto.RedeDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoramentoRedeService {

    private final ConcurrentHashMap<String, ConcurrentHashMap<String, List<RedeDTO>>> monitoramentoService = new ConcurrentHashMap<>();

    public void registrarRede(String usuario, String identificador, List<RedeDTO> rede) {

        ConcurrentHashMap<String, List<RedeDTO>> computadores = monitoramentoService.computeIfAbsent(
                usuario,
                chave -> new ConcurrentHashMap<>()
        );

        computadores.put(identificador, List.copyOf(rede));

    }

    public List<RedeDTO> buscarRede(String usuario, String identificador) {

        ConcurrentHashMap<String, List<RedeDTO>> computadores = monitoramentoService.get(usuario);

        if (computadores == null) {
            return null;
        }

        return computadores.get(identificador);
    }
}
