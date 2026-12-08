package com.pcmonitor.dto;

public record ArmazenamentoDTO(

        String identificador,
        String nome,
        String pontoMontagem,
        double espacoTotal,
        double espacoDisponivel,
        double espacoUtilizado,
        double porcentualUso,
        String unidade
) {
}
