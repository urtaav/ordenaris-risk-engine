package com.ordenaris.risk.rules;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.model.ProductoFinanciero;
import com.ordenaris.risk.result.ResultadoRegla;

// Regla 6 (modificadora): El arrendamiento financiero implica mayor exposición al riesgo
// por su naturaleza de largo plazo, por lo que se penaliza con un nivel adicional de riesgo.
public class ReglaProductoEstricto implements ReglaRiesgo {

    @Override
    public String getNombre() {
        return "Producto Estricto (Arrendamiento)";
    }

    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto, NivelRiesgo nivelActual) {
        boolean esArrendamiento = ProductoFinanciero.ARRENDAMIENTO_FINANCIERO
                .equals(contexto.getSolicitud().getProductoFinanciero());

        if (esArrendamiento) {
            NivelRiesgo nivelElevado = nivelActual.subir();
            return new ResultadoRegla(
                    getNombre(),
                    true,
                    nivelElevado,
                    "Producto ARRENDAMIENTO_FINANCIERO requiere nivel de riesgo adicional. "
                            + "Riesgo elevado de " + nivelActual + " a " + nivelElevado + "."
            );
        }

        return ResultadoRegla.noAplicada(getNombre(),
                "Producto " + contexto.getSolicitud().getProductoFinanciero()
                        + " no requiere penalización adicional.");
    }
}
