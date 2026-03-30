package com.ordenaris.risk.rules;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.result.ResultadoRegla;

// Regla 5 (modificadora): Un historial impecable de 12 pagos consecutivos sin refinanciamiento
// es señal de confiabilidad; se reduce el riesgo calculado hasta el momento en un nivel.
// No puede reducir RECHAZADO: la deuda vencida es un veto absoluto.
public class ReglaHistorialExcelente implements ReglaRiesgo {

    @Override
    public String getNombre() {
        return "Historial Excelente (12 pagos)";
    }

    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto, NivelRiesgo nivelActual) {
        boolean historialPerfecto = contexto.getHistorialPagos().isUltimos12PagosEnTiempo();

        // No se premia si la empresa ya fue rechazada por deuda vencida
        if (historialPerfecto && nivelActual != NivelRiesgo.RECHAZADO) {
            NivelRiesgo nivelReducido = nivelActual.bajar();
            return new ResultadoRegla(
                    getNombre(),
                    true,
                    nivelReducido,
                    "Los últimos 12 pagos fueron en tiempo y sin refinanciamiento. Riesgo reducido de "
                            + nivelActual + " a " + nivelReducido + "."
            );
        }

        String motivo = historialPerfecto
                ? "Historial excelente, pero no aplica reducción sobre RECHAZADO."
                : "El historial de pagos no cumple el criterio de excelencia (12 pagos a tiempo sin refinanciamiento).";

        return ResultadoRegla.noAplicada(getNombre(), motivo);
    }
}
