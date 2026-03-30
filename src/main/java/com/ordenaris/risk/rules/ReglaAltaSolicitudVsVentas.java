package com.ordenaris.risk.rules;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.result.ResultadoRegla;

import java.math.BigDecimal;

// Regla 2: Si el monto solicitado excede 8 veces las ventas promedio mensuales,
// la empresa no tiene capacidad de pago suficiente para cubrir el crédito.
public class ReglaAltaSolicitudVsVentas implements ReglaRiesgo {

    private static final BigDecimal FACTOR_LIMITE = new BigDecimal("8");

    @Override
    public String getNombre() {
        return "Alta Solicitud vs Ventas";
    }

    @Override
    public ResultadoRegla evaluar(ContextoEvaluacion contexto, NivelRiesgo nivelActual) {
        BigDecimal ventas = contexto.getDatosContables().getVentasPromedioMensual();
        BigDecimal monto  = contexto.getSolicitud().getMontoSolicitado();

        // Evitar división por cero: si no hay ventas, el riesgo es ALTO por defecto
        if (ventas == null || ventas.compareTo(BigDecimal.ZERO) == 0) {
            return new ResultadoRegla(
                    getNombre(), true, NivelRiesgo.ALTO,
                    "Ventas promedio mensuales igual a cero; no se puede determinar capacidad de pago.");
        }

        BigDecimal limite = ventas.multiply(FACTOR_LIMITE);

        if (monto.compareTo(limite) > 0) {
            return new ResultadoRegla(
                    getNombre(),
                    true,
                    NivelRiesgo.ALTO,
                    String.format("Monto solicitado $%s supera %sx las ventas promedio ($%s).",
                            monto.toPlainString(), FACTOR_LIMITE.toPlainString(), limite.toPlainString())
            );
        }

        return ResultadoRegla.noAplicada(getNombre(),
                String.format("Monto $%s dentro del límite de %sx ventas ($%s).",
                        monto.toPlainString(), FACTOR_LIMITE.toPlainString(), limite.toPlainString()));
    }
}
