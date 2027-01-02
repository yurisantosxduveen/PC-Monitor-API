package com.pcmonitor.Service;

import com.pcmonitor.dto.CpuDTO;
import com.pcmonitor.dto.RamDTO;
import com.pcmonitor.service.AlertasService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class AlertasServiceTest {

    private final AlertasService service = new AlertasService();

    @Test
    void naoDeveGerarAlertasQuandoConsumoForNormal() {

        CpuDTO cpu = new CpuDTO(
                "pc-01", "Intel Core i5", "Intel", 4, 8, 50.0
        );

        RamDTO ram = new RamDTO(
                "pc-01", 16.0, 6.4, 9.6, 60.0, "GB"
        );

        service.verificarAlertas(cpu, ram);

        assertTrue(service.buscarAlertas().isEmpty());

    }

    @Test
    void deveGerarAlertaQuandoCpuUltrapassarLimite() {

        CpuDTO cpu = new CpuDTO(
                "pc-01", "Intel core i5", "Intel", 4, 8, 90.0
        );

        RamDTO ram = new RamDTO(
                "pc-01", 16.0, 6.4, 9.6, 60.0, "GB"
        );

        service.verificarAlertas(cpu, ram);

        var alertas = service.buscarAlertas();

        assertEquals(1, alertas.size());

        assertEquals("CPU", alertas.getFirst().componente());

        assertEquals(90.0, alertas.getFirst().percentualUso());

    }

    @Test
    void deveGerarAlertaQuandoRamUltrapassarLimite() {

        CpuDTO cpu = new CpuDTO(
                "pc-01", "Intel Core i5", "Intel", 4, 8, 50.0
        );

        RamDTO ram = new RamDTO(
                "pc-01", 16.0, 0.8, 15.2, 95.0, "GB"
        );

        service.verificarAlertas(cpu, ram);

        var alertas = service.buscarAlertas();

        assertEquals(1, alertas.size());

        assertEquals("RAM", alertas.getFirst().componente());

        assertEquals(95.0, alertas.getFirst().percentualUso());

    }

    @Test
    void deveGerarDoisAlertasQuandoCpuERamUltrapassaremLimites() {

        CpuDTO cpu = new CpuDTO(
                "pc-01", "Intel Core i5", "Intel", 4, 8, 90.0
        );

        RamDTO ram = new RamDTO(
                "pc-01", 16.0, 0.8, 15.2, 95.0, "GB"
        );

        service.verificarAlertas(cpu, ram);

        var alertas = service.buscarAlertas();

        assertEquals(2, alertas.size());

        assertEquals("CPU", alertas.get(0).componente());
        assertEquals(90.0, alertas.get(0).percentualUso());

        assertEquals("RAM", alertas.get(1).componente());
        assertEquals(95.0, alertas.get(1).percentualUso());

    }

    @Test
    void naoDeveGerarAlertasQuandoConsumoEstiverNoLimite() {

        CpuDTO cpu = new CpuDTO(
                "pc-01", "Intel Core i5", "Intel", 4, 8, 80.0
        );

        RamDTO ram = new RamDTO(
                "pc-01", 16.0, 2.4, 13.6, 85.0, "GB"
        );

        service.verificarAlertas(cpu, ram);

        var alertas = service.buscarAlertas();

        assertTrue(alertas.isEmpty());
        assertTrue(alertas.isEmpty());

    }

    @Test
    void deveLimparAlertasQuandoConsumoVoltarAoNormal() {

        CpuDTO cpuAlta = new CpuDTO(
                "pc-01", "Intel Core i5", "Intel", 4, 8, 90.0
        );

        RamDTO ramAlta = new RamDTO(
                "pc-01", 16.0, 0.8, 15.2, 95.0, "GB"
        );

        service.verificarAlertas(cpuAlta, ramAlta);

        var alertas = service.buscarAlertas();

        assertEquals(2, alertas.size());

        CpuDTO cpuNormal = new CpuDTO(
                "pc-01", "Intel Core i5", "Intel", 4, 8, 50.0
        );

        RamDTO ramNormal = new RamDTO(
                "pc-01", 16.0, 6.4, 9.6, 60.0, "GB"
        );

        service.verificarAlertas(cpuNormal, ramNormal);

        assertTrue(service.buscarAlertas().isEmpty());

    }

}
















