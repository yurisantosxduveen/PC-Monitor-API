package com.pcmonitor.dto;

public record RamDTO(

        String identificador,
        double memoriaTotal,
        double memoriaDisponivel,
        double memoriaUtilizada,
        double percentualUso,
        String unidade
) {
}
