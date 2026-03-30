package com.ordenaris.risk;

import com.ordenaris.risk.engine.OrdenarisRiskEngine;
import com.ordenaris.risk.engine.RiskEngineFactory;
import com.ordenaris.risk.impl.MockDatosContablesProvider;
import com.ordenaris.risk.impl.MockHistorialPagosProvider;
import com.ordenaris.risk.impl.MockVerificacionLegalProvider;
import com.ordenaris.risk.model.ProductoFinanciero;
import com.ordenaris.risk.model.SolicitudCredito;
import com.ordenaris.risk.result.ResultadoEvaluacion;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Punto de entrada de demostración.
 * Ejecuta 4 escenarios que cubren los caminos principales del motor.
 *
 * Para compilar y ejecutar ver README.md.
 */
public class Main {

    public static void main(String[] args) {

        // Inicializar los proveedores mock con datos de prueba
        MockDatosContablesProvider    contables = new MockDatosContablesProvider();
        MockHistorialPagosProvider    historial = new MockHistorialPagosProvider();
        MockVerificacionLegalProvider legal     = new MockVerificacionLegalProvider();

        // Empresa 1: deuda vencida >90 días -> RECHAZADO
        contables.registrar("EMP001", new BigDecimal("500000"), new BigDecimal("200000"),
                new BigDecimal("1000000"), LocalDate.of(2020, 1, 1));
        historial.registrar("EMP001", 120, false);
        legal.registrar("EMP001", false, false);

        // Empresa 2: monto 10x ventas + empresa nueva + historial excelente -> MEDIO/ALTO
        contables.registrar("EMP002", new BigDecimal("100000"), new BigDecimal("50000"),
                new BigDecimal("300000"), LocalDate.now().minusMonths(10));
        historial.registrar("EMP002", 0, true);
        legal.registrar("EMP002", false, false);

        // Empresa 3: juicio mercantil activo + arrendamiento financiero -> RECHAZADO/ALTO
        contables.registrar("EMP003", new BigDecimal("800000"), new BigDecimal("400000"),
                new BigDecimal("2000000"), LocalDate.of(2018, 6, 1));
        historial.registrar("EMP003", 0, false);
        legal.registrar("EMP003", true, false);

        // Empresa 4: empresa consolidada, historial excelente, línea operativa -> BAJO
        contables.registrar("EMP004", new BigDecimal("600000"), new BigDecimal("100000"),
                new BigDecimal("3000000"), LocalDate.of(2015, 3, 15));
        historial.registrar("EMP004", 0, true);
        legal.registrar("EMP004", false, false);

        // Construir el motor con la configuración estándar
        OrdenarisRiskEngine motor = RiskEngineFactory.crearMotorEstandar(contables, historial, legal);

        // Ejecutar y mostrar cada escenario
        ejecutarEscenario(motor, "EMP001", new BigDecimal("1000000"),
                ProductoFinanciero.LINEA_OPERATIVA,       "Escenario 1 - Deuda vencida grave");

        ejecutarEscenario(motor, "EMP002", new BigDecimal("1200000"),
                ProductoFinanciero.CREDITO_REVOLVENTE,    "Escenario 2 - Empresa nueva, monto elevado");

        ejecutarEscenario(motor, "EMP003", new BigDecimal("500000"),
                ProductoFinanciero.ARRENDAMIENTO_FINANCIERO, "Escenario 3 - Juicio mercantil + arrendamiento");

        ejecutarEscenario(motor, "EMP004", new BigDecimal("300000"),
                ProductoFinanciero.LINEA_OPERATIVA,       "Escenario 4 - Empresa sana, historial excelente");
    }

    private static void ejecutarEscenario(OrdenarisRiskEngine motor,
                                           String empresaId,
                                           BigDecimal monto,
                                           ProductoFinanciero producto,
                                           String descripcion) {
        System.out.println("\n========================================");
        System.out.println(" " + descripcion);
        System.out.println("========================================");

        SolicitudCredito solicitud = new SolicitudCredito(
                empresaId, monto, producto, LocalDate.now());

        ResultadoEvaluacion resultado = motor.evaluar(solicitud);
        System.out.println(resultado);
    }
}
