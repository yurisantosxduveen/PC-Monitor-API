package com.pcmonitor.dto;

public record SistemaOperacionalDTO(

        String nome,
        String fabricante,
        String versao,
        int arquitetura,
        String usuario,
        double tempoLigadoHoras
) {
}
