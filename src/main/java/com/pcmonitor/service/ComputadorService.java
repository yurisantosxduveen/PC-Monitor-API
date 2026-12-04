
package com.pcmonitor.service;

import com.pcmonitor.dto.ComputadorDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ComputadorService {

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<ComputadorDTO>> computadores =
            new ConcurrentHashMap<>();


    public void registrarComputador(String usuario, ComputadorDTO computador) {

        CopyOnWriteArrayList<ComputadorDTO> lista = computadores.computeIfAbsent(
                usuario,
                chave -> new CopyOnWriteArrayList<>()
        );

        synchronized (lista) {

            int indice = -1;

            for (int i = 0; i < lista.size(); i++) {

                if (lista.get(i).identificador().equals(computador.identificador())) {
                    indice = i;
                    break;
                }
            }

            if (indice != -1) {
                lista.set(indice, computador);
                System.out.println("Computador atualizado: " + computador.identificador());
            } else {
                lista.add(computador);
                System.out.println("Novo computador cadastrado: " + computador.identificador());
            }
        }
    }


    public List<ComputadorDTO> buscarComputadores(String usuario) {

        return computadores.getOrDefault(
                usuario,
                new CopyOnWriteArrayList<>()
        );
    }


    public boolean removerComputador(String usuario, String identificador) {

        CopyOnWriteArrayList<ComputadorDTO> lista = computadores.get(usuario);

        if (lista == null) {
            return false;
        }

        synchronized (lista) {
            return lista.removeIf(
                    computador -> computador.identificador().equals(identificador)
            );
        }
    }

    public boolean possuiComputador(String usuario, String identificador) {

        List<ComputadorDTO> lista = computadores.get(usuario);

        if (lista == null) {
            return false;
        }

        return lista.stream()
                .anyMatch(computador ->
                        computador.identificador().equals(identificador)
                );
    }

}
