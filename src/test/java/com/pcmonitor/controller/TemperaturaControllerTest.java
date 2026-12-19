package com.pcmonitor.controller;

import com.pcmonitor.dto.TemperaturaDTO;
import com.pcmonitor.service.TemperaturaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TemperaturaControllerTest {

    @Mock
    private TemperaturaService service;

    @InjectMocks
    private TemperaturaController controller;

    @Test
    void deveRetornarTemperaturaCorretamente() {

        when(service.buscarTemperaturaMaxima()).thenReturn(75.0);

        when(service.buscarTemperaturaMedia()).thenReturn(60.0);

        TemperaturaDTO resultado = controller.consultarTemperatura();

       assertEquals(75.0, resultado.temperaturaMaxima());
       assertEquals(60.0, resultado.temperaturaMedia());
       assertEquals("°C", resultado.unidade());

       verify(service).buscarTemperaturaMaxima();
       verify(service).buscarTemperaturaMedia();

    }


}
