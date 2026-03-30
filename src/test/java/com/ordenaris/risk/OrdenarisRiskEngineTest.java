package com.ordenaris.risk;

import com.ordenaris.risk.engine.OrdenarisRiskEngine;
import com.ordenaris.risk.engine.RiskEngineFactory;
import com.ordenaris.risk.impl.MockDatosContablesProvider;
import com.ordenaris.risk.impl.MockHistorialPagosProvider;
import com.ordenaris.risk.impl.MockVerificacionLegalProvider;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.model.ProductoFinanciero;
import com.ordenaris.risk.model.SolicitudCredito;
import com.ordenaris.risk.result.ResultadoEvaluacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Pruebas de integración del motor.
 * Cada test configura un escenario específico y verifica el nivel de riesgo esperado.
 */
class OrdenarisRiskEngineTest {

    private MockDatosContablesProvider    contables;
    private MockHistorialPagosProvider    historial;
    private MockVerificacionLegalProvider legal;
    private OrdenarisRiskEngine           motor;

    @BeforeEach
    void setUp() {
        contables = new MockDatosContablesProvider();
        historial = new MockHistorialPagosProvider();
        legal     = new MockVerificacionLegalProvider();
        motor     = RiskEngineFactory.crearMotorEstandar(contables, historial, legal);
    }

    // Registra una empresa con todos los datos necesarios en los tres proveedores
    private void registrarEmpresa(String id,
                                   BigDecimal ventas,
                                   LocalDate constitucion,
                                   int diasDeuda,
                                   boolean historialOk,
                                   boolean juicioActivo) {
        contables.registrar(id, ventas, BigDecimal.valueOf(100000), BigDecimal.valueOf(500000), constitucion);
        historial.registrar(id, diasDeuda, historialOk);
        legal.registrar(id, juicioActivo, false);
    }

    @Test
    @DisplayName("Regla 1: Deuda vencida >90 días resulta en RECHAZADO")
    void deudaVencidaSuperior90Dias_debeRechazar() {
        registrarEmpresa("E1", BigDecimal.valueOf(500000),
                LocalDate.of(2019, 1, 1), 91, false, false);

        SolicitudCredito solicitud = new SolicitudCredito(
                "E1", BigDecimal.valueOf(1000000), ProductoFinanciero.LINEA_OPERATIVA, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        assertEquals(NivelRiesgo.RECHAZADO, resultado.getNivelRiesgo());
    }

    @Test
    @DisplayName("Regla 2: Monto >8x ventas resulta en ALTO")
    void montoMayorA8VecesVentas_debeSerAlto() {
        registrarEmpresa("E2", BigDecimal.valueOf(100000),
                LocalDate.of(2019, 1, 1), 0, false, false);

        // 900001 > 8 * 100000 = 800000
        SolicitudCredito solicitud = new SolicitudCredito(
                "E2", BigDecimal.valueOf(900001), ProductoFinanciero.LINEA_OPERATIVA, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        assertEquals(NivelRiesgo.ALTO, resultado.getNivelRiesgo());
    }

    @Test
    @DisplayName("Regla 3: Empresa con menos de 18 meses no puede ser BAJO")
    void empresaMenorA18Meses_nivelMinimoDébeMedium() {
        registrarEmpresa("E3", BigDecimal.valueOf(500000),
                LocalDate.now().minusMonths(10), 0, false, false);

        SolicitudCredito solicitud = new SolicitudCredito(
                "E3", BigDecimal.valueOf(100000), ProductoFinanciero.LINEA_OPERATIVA, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        // El nivel no puede ser BAJO; como mínimo debe ser MEDIO
        assertNotNull(resultado.getNivelRiesgo());
        assertEquals(true, resultado.getNivelRiesgo().ordinal() >= NivelRiesgo.MEDIO.ordinal());
    }

    @Test
    @DisplayName("Regla 4: Juicio mercantil activo resulta en ALTO")
    void juicioMercantilActivo_debeSerAlto() {
        registrarEmpresa("E4", BigDecimal.valueOf(500000),
                LocalDate.of(2019, 1, 1), 0, false, true);

        SolicitudCredito solicitud = new SolicitudCredito(
                "E4", BigDecimal.valueOf(100000), ProductoFinanciero.LINEA_OPERATIVA, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        assertEquals(NivelRiesgo.ALTO, resultado.getNivelRiesgo());
    }

    @Test
    @DisplayName("Regla 5: Historial excelente reduce MEDIO a BAJO en empresa sana")
    void historialExcelente_reduceRiesgoEnUnNivel() {
        // Empresa con 10 meses -> regla 3 la pone en MEDIO; historial excelente la baja a BAJO
        registrarEmpresa("E5", BigDecimal.valueOf(500000),
                LocalDate.now().minusMonths(10), 0, true, false);

        SolicitudCredito solicitud = new SolicitudCredito(
                "E5", BigDecimal.valueOf(100000), ProductoFinanciero.LINEA_OPERATIVA, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        assertEquals(NivelRiesgo.BAJO, resultado.getNivelRiesgo());
    }

    @Test
    @DisplayName("Regla 6: Arrendamiento financiero sube el riesgo en un nivel")
    void arrendamientoFinanciero_elevaRiesgoEnUnNivel() {
        // Empresa sana -> nivel base BAJO; arrendamiento la sube a MEDIO
        registrarEmpresa("E6", BigDecimal.valueOf(500000),
                LocalDate.of(2019, 1, 1), 0, false, false);

        SolicitudCredito solicitud = new SolicitudCredito(
                "E6", BigDecimal.valueOf(100000),
                ProductoFinanciero.ARRENDAMIENTO_FINANCIERO, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        assertEquals(NivelRiesgo.MEDIO, resultado.getNivelRiesgo());
    }

    @Test
    @DisplayName("Empresa ideal: consolidada, historial excelente, línea operativa -> BAJO")
    void empresaIdeal_debeSerBajo() {
        registrarEmpresa("E7", BigDecimal.valueOf(600000),
                LocalDate.of(2015, 1, 1), 0, true, false);

        SolicitudCredito solicitud = new SolicitudCredito(
                "E7", BigDecimal.valueOf(300000), ProductoFinanciero.LINEA_OPERATIVA, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        assertEquals(NivelRiesgo.BAJO, resultado.getNivelRiesgo());
    }

    @Test
    @DisplayName("Resultado incluye lista de reglas evaluadas no vacía")
    void resultado_debeIncluirReglasEvaluadas() {
        registrarEmpresa("E8", BigDecimal.valueOf(300000),
                LocalDate.of(2019, 1, 1), 0, false, false);

        SolicitudCredito solicitud = new SolicitudCredito(
                "E8", BigDecimal.valueOf(100000), ProductoFinanciero.LINEA_OPERATIVA, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);

        assertNotNull(resultado.getReglasEvaluadas());
        assertEquals(false, resultado.getReglasEvaluadas().isEmpty());
        assertNotNull(resultado.getMotivoFinal());
    }
}
