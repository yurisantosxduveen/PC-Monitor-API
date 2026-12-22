package com.pcmonitor.Service;

import com.pcmonitor.service.TemperaturaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TemperaturaServiceTest {

    @Mock
    private HttpClient client;

    @Mock
    private HttpResponse<String> response;

    @InjectMocks
    private TemperaturaService service;

    @Test
    void deveRetornarTemperaturaMaximaCorretamente() throws Exception {

        String json = """
                {
                    "SensorId": "/intelcpu/0/temperature/0",
                    "Value": "75,5 °C"
                }
                """;

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);

        when(client.send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        )).thenReturn(response);

        double resutltado = service.buscarTemperaturaMaxima();

        assertEquals(75.5, resutltado);

        verify(client).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );

    }

    @Test
    void deveLancarExcecaoQuandoRespostaHttpForInvalida() throws Exception {

        when(response.statusCode()).thenReturn(500);

        when(client.send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        )).thenReturn(response);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.buscarTemperaturaMaxima()
        );

        assertEquals(
                "Erro ao consultar sensores. Status: 500",
                exception.getMessage()
        );

        verify(response, never()).body();

    }

    @Test
    void DeveLancarExcecaoQuandoSensorNaoForEncontrado() throws Exception {

        String json = """
        {
            "SensorId": "/intelcpu/0/temperature/99",
            "Value": "50,0 °C"
        }
        """;

        when(response.statusCode())
                .thenReturn(200);

        when(response.body())
                .thenReturn(json);

        when(client.send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        )).thenReturn(response);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.buscarTemperaturaMaxima()
        );

        assertEquals(
                "Sensor não encontrado: /intelcpu/0/temperature/0",
                exception.getMessage()
        );

        verify(response).body();

    }

    @Test
    void deveLancarExcecaoQuandoOcorrerFalhaDeConexao() throws Exception {

        when(client.send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        )).thenThrow(new IOException("Falha na conexão"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.buscarTemperaturaMedia()
        );

        assertEquals(
                "Erro ao consultar sensores",
                exception.getMessage()
        );

        verifyNoInteractions(response);

    }

    @Test
    void deveLancarExcecaoQuandoConsultaForInterrompida() throws Exception {

        when(client.send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        )).thenThrow(new InterruptedException("Consulta interrompida"));

        try {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.buscarTemperaturaMaxima()
        );

        assertEquals("Consulta interrompida.", exception.getMessage());


        assertInstanceOf(InterruptedException.class, exception.getCause());

        assertTrue(Thread.currentThread().isInterrupted());

        } finally {

            Thread.interrupted();

        }

    }


 }
