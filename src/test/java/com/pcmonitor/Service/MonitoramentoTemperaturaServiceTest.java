package com.pcmonitor.Service;

import com.pcmonitor.dto.TemperaturaAgentDTO;
import com.pcmonitor.service.MonitoramentoTemperaturaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
    void deveRetornarNullQuandoComputadorNaoExiste() {
        String usuario = "user-test";
        String identificador = "computador-inexistente";

        TemperaturaAgentDTO resultado = service.buscarTemperatura(usuario, identificador);

        assertNull(resultado);

    }

    @Test
    void deveRetornarNullQuandoUsuarioNaoExiste() {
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

        TemperaturaAgentDTO resultado = service.buscarTemperatura("usuario-inexistente", identificador);

        assertNull(resultado);
    }

    @Test
    void deveAtualizarTemperatureExistente() {
        String usuario = "user-test";
        String identificador = "computador-01";

        TemperaturaAgentDTO dtoAntigo = new TemperaturaAgentDTO(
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

        TemperaturaAgentDTO dtoNovo = new TemperaturaAgentDTO(
                identificador,
                60.0,
                45.0,
                52.0,
                58.0,
                50.0,
                55.0,
                null,
                List.of(),
                List.of(),
                "°C",
                true,
                "Libre Hardware Monitor",
                Instant.now()

        );

        service.salvarTemperatura(usuario, dtoAntigo);

        service.salvarTemperatura(usuario, dtoNovo);

        TemperaturaAgentDTO resultado = service.buscarTemperatura(usuario, identificador);

        assertEquals(dtoNovo, resultado);

    }

    @Test
    void deveIsolarTemperaturasEntreUsuarios() {
        String usuario1 = "user-test-01";
        String usuario2 = "user-test-02";
        String identificador = "computador-01";

        TemperaturaAgentDTO dtoUsuario1 = new TemperaturaAgentDTO(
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

        TemperaturaAgentDTO dtoUsuario02 = new TemperaturaAgentDTO(
                identificador,
                60.0,
                45.0,
                52.0,
                58.0,
                50.0,
                55.0,
                null,
                List.of(),
                List.of(),
                "°C",
                true,
                "Libre Hardware Monitor",
                Instant.now()
        );

        service.salvarTemperatura(usuario1, dtoUsuario1);

        service.salvarTemperatura(usuario2, dtoUsuario02);

        TemperaturaAgentDTO resultado1 = service.buscarTemperatura(usuario1, identificador);
        TemperaturaAgentDTO resultado2 = service.buscarTemperatura(usuario2, identificador);

        assertEquals(dtoUsuario1, resultado1);
        assertEquals(dtoUsuario02, resultado2);

    }

    @Test
    void deveIsolarTemperaturasEntreComputadores() {
        String usuario = "user-test";
        String identificador1 = "computador-01";
        String identificador2 = "computador-02";

        TemperaturaAgentDTO dtoComputador1 = new TemperaturaAgentDTO(
                identificador1,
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

       TemperaturaAgentDTO dtoComputador2 = new TemperaturaAgentDTO(
               identificador2,
               60.0,
               45.0,
               52.0,
               58.0,
               50.0,
               55.0,
               null,
               List.of(),
               List.of(),
               "°C",
               true,
               "Libre Hardware Monitor",
               Instant.now()

       );

       service.salvarTemperatura(usuario, dtoComputador1);
       service.salvarTemperatura(usuario, dtoComputador2);

       TemperaturaAgentDTO resultado1 = service.buscarTemperatura(usuario, identificador1);
       TemperaturaAgentDTO resultado2 = service.buscarTemperatura(usuario, identificador2);

       assertEquals(dtoComputador1, resultado1);
       assertEquals(dtoComputador2, resultado2);

    }

    @Test
    void deveSalvarTemperaturaIndisponivel() {

        String usuario = "user-test";
        String identificador = "computador-01";

        TemperaturaAgentDTO dtoIndisponivel = new TemperaturaAgentDTO(
                identificador,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                "°C",
                false,
                "Libre Hardware Monitor",
                Instant.now()

        );

        service.salvarTemperatura(usuario, dtoIndisponivel);

        TemperaturaAgentDTO resultado = service.buscarTemperatura(usuario, identificador);

        assertEquals(dtoIndisponivel, resultado);

        assertFalse(resultado.disponivel());

        assertNull(resultado.temperaturaMaxima());

    }

    @Test
    void deveRetornarNullQuandoComputadorNaoPertenceAoUsuario() {

        String usuario = "user-test";
        String identificador = "computador-01";
        String identificadorInexistente = "computador-02";

        TemperaturaAgentDTO dtoComputador = new TemperaturaAgentDTO(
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

        service.salvarTemperatura(usuario, dtoComputador);

        TemperaturaAgentDTO resultado = service.buscarTemperatura(usuario, identificadorInexistente);

        assertNull(resultado);

    }

}









