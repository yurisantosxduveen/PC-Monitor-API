package com.pcmonitor.Service;

import com.pcmonitor.dto.TemperaturaAgentDTO;
import com.pcmonitor.dto.TemperaturaArmazenamentoDTO;
import com.pcmonitor.dto.TemperaturaNucleoDTO;
import com.pcmonitor.service.MonitoramentoTemperaturaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class MonitoramentoTemperaturaServiceTest {

    private MonitoramentoTemperaturaService service;

    @BeforeEach
    void setUp() {
        service = new MonitoramentoTemperaturaService();

    }

    @Test
    void deveSalvarTemperaturaComSucesso() {
        String usuario = "user-test";
        String identificador = "computador-01";

        TemperaturaAgentDTO dto = new TemperaturaAgentDTO(
                identificador,
                50.0,
                35.0,
                42.0,
                48.0,
                40.0,
                45.0,
                null,
                List.of(),
                List.of(),
                "°C",
                true,
                "Libre Hardware Monitor",
                Instant.now()
        );

        service.salvarTemperatura(usuario, dto);

        TemperaturaAgentDTO resultado = service.buscarTemperatura(usuario, identificador);

        assertEquals(dto, resultado);

    }

    @Test
    void deveRetornarNullQuandoComputadoreNaoExiste() {
        String usuario = "user-test";
        String identificador = "computador-inexistente";

        TemperaturaAgentDTO resultado = service.buscarTemperatura(usuario, identificador);

        assertNull(resultado);

    }

    @Test
    void deveRetornarNullQuandoUsuarioNaoExiste() {
        String usuario = "user-test";
        String identificador = "computador-01";

        TemperaturaAgentDTO resultado = service.buscarTemperatura("usuario-inexistente", identificador);

        assertNull(resultado);
    }


}









