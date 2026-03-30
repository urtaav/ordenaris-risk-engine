package com.ordenaris.risk.rules;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.result.ResultadoRegla;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Regla 3: Empresas con menos de 18 meses de operación tienen historial insuficiente,
// por lo que el riesgo mínimo que se les puede asignar es MEDIO.
public class ReglaEmpresaNueva implements ReglaRiesgo {

    private static final int MESES_MINIMOS = 18;

    @Override
    public String getNombre() {
        return "Empresa Nueva (<18 meses)";
    }

    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto, NivelRiesgo nivelActual) {
        LocalDate constitucion = contexto.getDatosContables().getFechaConstitucion();
        LocalDate referencia   = contexto.getSolicitud().getFechaSolicitud();

        long mesesExistencia = ChronoUnit.MONTHS.between(constitucion, referencia);

        if (mesesExistencia < MESES_MINIMOS) {
            // Solo eleva el riesgo si el nivel actual es BAJO; no penaliza doble si ya es MEDIO+
            NivelRiesgo nivelResultante = NivelRiesgo.MEDIO.max(nivelActual);
            return new ResultadoRegla(
                    getNombre(),
                    true,
                    nivelResultante,
                    String.format("Empresa tiene %d meses de existencia. Mínimo requerido: %d meses.",
                            mesesExistencia, MESES_MINIMOS)
            );
        }

        return ResultadoRegla.noAplicada(getNombre(),
                String.format("Empresa con %d meses de existencia, supera los %d meses requeridos.",
                        mesesExistencia, MESES_MINIMOS));
    }
}
