package com.ordenaris.risk.engine;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.DatosContables;
import com.ordenaris.risk.model.HistorialPagos;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.model.SolicitudCredito;
import com.ordenaris.risk.model.VerificacionLegal;
import com.ordenaris.risk.provider.DatosContablesProvider;
import com.ordenaris.risk.provider.HistorialPagosProvider;
import com.ordenaris.risk.provider.VerificacionLegalProvider;
import com.ordenaris.risk.result.ResultadoEvaluacion;
import com.ordenaris.risk.result.ResultadoRegla;
import com.ordenaris.risk.rules.ReglaRiesgo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Núcleo del sistema de evaluación de riesgo crediticio de Ordenaris.
 *
 * Responsabilidades:
 *  1. Orquestar la consulta a los tres proveedores de datos.
 *  2. Ejecutar las reglas en el orden registrado.
 *  3. Acumular el nivel de riesgo y construir el reporte final.
 *
 * El motor NO conoce las implementaciones concretas de proveedores ni reglas;
 * todo se inyecta vía constructor para garantizar bajo acoplamiento (DIP).
 */
public class OrdenarisRiskEngine {

    private final DatosContablesProvider   datosContablesProvider;
    private final HistorialPagosProvider   historialPagosProvider;
    private final VerificacionLegalProvider verificacionLegalProvider;

    // Lista ordenada de reglas; el orden importa porque las reglas modificadoras
    // (historial excelente, producto estricto) dependen del nivel acumulado previo.
    private final List<ReglaRiesgo> reglas;

    public OrdenarisRiskEngine(DatosContablesProvider datosContablesProvider,
                                HistorialPagosProvider historialPagosProvider,
                                VerificacionLegalProvider verificacionLegalProvider,
                                List<ReglaRiesgo> reglas) {
        if (datosContablesProvider == null)    throw new IllegalArgumentException("datosContablesProvider requerido");
        if (historialPagosProvider == null)    throw new IllegalArgumentException("historialPagosProvider requerido");
        if (verificacionLegalProvider == null) throw new IllegalArgumentException("verificacionLegalProvider requerido");
        if (reglas == null || reglas.isEmpty()) throw new IllegalArgumentException("Se requiere al menos una regla");

        this.datosContablesProvider    = datosContablesProvider;
        this.historialPagosProvider    = historialPagosProvider;
        this.verificacionLegalProvider = verificacionLegalProvider;
        this.reglas = Collections.unmodifiableList(new ArrayList<>(reglas));
    }

    /**
     * Punto de entrada principal del motor.
     * Dado una solicitud, devuelve el resultado completo de la evaluación.
     */
    public ResultadoEvaluacion evaluar(SolicitudCredito solicitud) {
        if (solicitud == null) throw new IllegalArgumentException("La solicitud no puede ser nula");

        // Paso 1: Consultar las tres fuentes de datos externas
        DatosContables   datosContables    = datosContablesProvider.obtenerDatos(solicitud.getEmpresaId());
        HistorialPagos   historialPagos    = historialPagosProvider.obtenerHistorial(solicitud.getEmpresaId());
        VerificacionLegal verificacionLegal = verificacionLegalProvider.verificar(solicitud.getEmpresaId());

        // Paso 2: Construir el contexto compartido para todas las reglas
        ContextoEvaluacion contexto = new ContextoEvaluacion(
                solicitud, datosContables, historialPagos, verificacionLegal);

        // Paso 3: Ejecutar las reglas en orden, acumulando el nivel de riesgo
        List<ResultadoRegla> resultados = new ArrayList<>();
        NivelRiesgo nivelAcumulado = NivelRiesgo.BAJO; // punto de partida neutro

        for (ReglaRiesgo regla : reglas) {
            ResultadoRegla resultado = regla.evaluar(contexto, nivelAcumulado);
            resultados.add(resultado);

            // Si la regla aplica, actualiza el nivel acumulado con el impacto de la regla
            if (resultado.isAplicada() && resultado.getImpacto() != null) {
                nivelAcumulado = resultado.getImpacto();
            }

            // Cortocircuito: si ya es RECHAZADO, no tiene sentido evaluar más reglas
            // (excepto las que deban registrarse igual; aquí optamos por detener)
            if (nivelAcumulado == NivelRiesgo.RECHAZADO) {
                break;
            }
        }

        // Paso 4: Construir el motivo final a partir de las reglas que sí aplicaron
        String motivoFinal = construirMotivo(resultados, nivelAcumulado);

        return new ResultadoEvaluacion(nivelAcumulado, resultados, motivoFinal);
    }

    // Genera un texto descriptivo con las reglas que tuvieron impacto en el resultado
    private String construirMotivo(List<ResultadoRegla> resultados, NivelRiesgo nivelFinal) {
        List<String> reglasAplicadas = resultados.stream()
                .filter(ResultadoRegla::isAplicada)
                .map(ResultadoRegla::getNombreRegla)
                .collect(Collectors.toList());

        if (reglasAplicadas.isEmpty()) {
            return "Sin reglas de riesgo activas. Nivel base: " + nivelFinal;
        }

        return "Nivel " + nivelFinal + " determinado por: " + String.join(", ", reglasAplicadas);
    }
}
