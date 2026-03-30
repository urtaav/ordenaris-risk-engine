package com.ordenaris.risk.rules;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.result.ResultadoRegla;

// Regla 1: Si la empresa tiene deuda vencida hace más de 90 días, se rechaza de inmediato.
// Es la regla más severa y tiene prioridad sobre cualquier otra.
public class ReglaDeudaActiva implements ReglaRiesgo {

    private static final int DIAS_LIMITE = 90;

    @Override
    public String getNombre() {
        return "Deuda Activa >90 días";
    }

    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto, NivelRiesgo nivelActual) {
        int diasVencida = contexto.getHistorialPagos().getDiasDeudaVencida();

        if (diasVencida > DIAS_LIMITE) {
            return new ResultadoRegla(
                    getNombre(),
                    true,
                    NivelRiesgo.RECHAZADO,
                    "Deuda vencida de " + diasVencida + " días supera el límite de " + DIAS_LIMITE + " días."
            );
        }

        return ResultadoRegla.noAplicada(getNombre(),
                "Sin deuda vencida superior a " + DIAS_LIMITE + " días (" + diasVencida + " días registrados).");
    }
}
