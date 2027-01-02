package com.pcmonitor.Service;

import com.pcmonitor.dto.CpuDTO;
import com.pcmonitor.service.MonitoramentoCpuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class MonitoramentoCpuServiceTest {

    private MonitoramentoCpuService service;

    @BeforeEach
    void setUp() {
        service = new MonitoramentoCpuService();
    }

    @Test
    void deveRegistrarCpuComSucesso() {

        String usuario = "user-test";
        String identificador = "pc-01";

        CpuDTO cpu = new CpuDTO(
                identificador, "Intel Core i5", "Intel", 4, 8, 50.0
        );

        service.registrarCpu(usuario, cpu);

        CpuDTO resultado = service.buscarCpu(usuario, identificador);

        assertEquals(cpu, resultado);

    }

    @Test
    void deveRetornarNullQuandoUsuarioNaoExistir() {

        String usuario = "usuario-inexistente";
        String identificador = "pc-01";

        CpuDTO resultado = service.buscarCpu(usuario, identificador);

        assertNull(resultado);

    }

    @Test
    void deveRetornarNullQuandoComputadorNaoExistir() {

        String usuario = "user-test";
        String identificador = "pc-01";
        String identificadorInexistente = "pc-02";

        CpuDTO cpu = new CpuDTO(
                identificador, "Intel Core i5", "Intel", 4, 8, 50.0
        );

        service.registrarCpu(usuario, cpu);

        CpuDTO resultado = service.buscarCpu(usuario, identificadorInexistente);

        assertNull(resultado);

    }

    @Test
    void deveAtualizarDadosDaCpuQuandoIdentificadorJaExistir() {

        String usuario = "user-test";
        String identificador = "pc-01";

        CpuDTO cpuAntiga = new CpuDTO(
                identificador, "Intel Core i5", "Intel", 4, 8, 50.0
        );

        CpuDTO cpuAtualizada = new CpuDTO(
                identificador, "Intel Core i5", "Intel", 4, 8, 85.0
        );

        service.registrarCpu(usuario, cpuAntiga);
        service.registrarCpu(usuario, cpuAtualizada);

        CpuDTO resultado = service.buscarCpu(usuario, identificador);

        assertEquals(cpuAtualizada, resultado);

    }

    @Test
    void deveRegistrarDoisComputadoresParaMesmoUsuario() {

        String usuario = "user-test";
        String identificador1 = "pc-01";
        String identificador2 = "pc-02";

        CpuDTO cpu1 = new CpuDTO(
                identificador1, "Intel Core i5", "Intel", 4, 8, 50.0
        );

        CpuDTO cpu2 = new CpuDTO(
                identificador2, "Intel Core i7", "Intel", 8, 16, 75.0
        );

        service.registrarCpu(usuario, cpu1);
        service.registrarCpu(usuario, cpu2);

        CpuDTO resultado1 = service.buscarCpu(usuario, identificador1);
        CpuDTO resultado2 = service.buscarCpu(usuario, identificador2);

        assertEquals(cpu1, resultado1);
        assertEquals(cpu2, resultado2);

    }

    @Test
    void eveManterDadosDaCpuIsoladosEntreUsuarios() {

        String usuario1 = "usuario-01";
        String usuario2 = "usuario-02";
        String identificador = "pc-01";

        CpuDTO cpu1 = new CpuDTO(
                identificador, "Intel Core i5", "Intel", 4, 8, 50.0
        );

        CpuDTO cpu2 = new CpuDTO(
                identificador, "Intel Core i7", "Intel", 8, 16, 75.0
        );

        service.registrarCpu(usuario1, cpu1);
        service.registrarCpu(usuario2, cpu2);

        CpuDTO resultado1 = service.buscarCpu(usuario1, identificador);
        CpuDTO resultado2 = service.buscarCpu(usuario2, identificador);

        assertEquals(cpu1, resultado1);
        assertEquals(cpu2, resultado2);

    }


}

















