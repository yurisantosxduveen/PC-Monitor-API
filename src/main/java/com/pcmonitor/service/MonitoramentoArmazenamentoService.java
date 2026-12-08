package com.pcmonitor.service;

import com.pcmonitor.dto.ArmazenamentoDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoramentoArmazenamentoService {

    private final ConcurrentHashMap<String,
            ConcurrentHashMap<String, List<ArmazenamentoDTO>>>
            monitoramentoArmazenamento = new ConcurrentHashMap<>();

    public void registrarArmazenamento(
            String usuario,
            String identificador,
            List<ArmazenamentoDTO> armazenamento) {

        ConcurrentHashMap<String, List<ArmazenamentoDTO>> computadores =
                monitoramentoArmazenamento.computeIfAbsent(
                        usuario,
                        chave -> new ConcurrentHashMap<>()
                );

        computadores.put(identificador, List.copyOf(armazenamento));
    }

    public List<ArmazenamentoDTO> buscarArmazenamento(
            String usuario, String identificador) {

        ConcurrentHashMap<String, List<ArmazenamentoDTO>> computadores =
                monitoramentoArmazenamento.get(usuario);

        if (computadores == null) {
            return null;
        }

        return computadores.get(identificador);
    }
}