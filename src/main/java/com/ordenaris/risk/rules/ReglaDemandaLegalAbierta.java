package com.ordenaris.risk.rules;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.result.ResultadoRegla;

// Regla 4: La existencia de un juicio mercantil en curso representa un riesgo
// patrimonial directo que obliga a clasificar la solicitud como ALTO.
public class ReglaDemandaLegalAbierta implements ReglaRiesgo {

    @Override
    public String getNombre() {
        return "Demanda Legal Abierta";
    }

    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto, NivelRiesgo nivelActual) {
        boolean juicioActivo = contexto.getVerificacionLegal().isJuicioMercantilActivo();

        if (juicioActivo) {
            return new ResultadoRegla(
                    getNombre(),
                    true,
                    NivelRiesgo.ALTO,
                    "Existe un juicio mercantil activo contra la empresa."
            );
        }

        return ResultadoRegla.noAplicada(getNombre(),
                "No se encontraron juicios mercantiles activos.");
    }
}
