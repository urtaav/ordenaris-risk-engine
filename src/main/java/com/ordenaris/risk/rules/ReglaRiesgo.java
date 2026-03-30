package com.ordenaris.risk.rules;

import com.ordenaris.risk.model.ContextoEvaluacion;
import com.ordenaris.risk.model.NivelRiesgo;
import com.ordenaris.risk.result.ResultadoRegla;

// Contrato que deben implementar todas las reglas de negocio del motor.
// Permite agregar nuevas reglas sin modificar el núcleo del motor (Open/Closed).
public interface ReglaRiesgo {

    /**
     * Nombre identificador de la regla, usado en el reporte final.
     */
    String getNombre();

    /**
     * Evalúa la regla sobre el contexto enriquecido y devuelve su resultado.
     * Recibe también el nivel de riesgo acumulado hasta ese momento,
     * para que reglas modificadoras (subir/bajar) puedan calcularlo correctamente.
     *
     * @param contexto     datos completos de la solicitud y fuentes externas
     * @param nivelActual  nivel de riesgo calculado por reglas anteriores
     * @return resultado con indicación de si la regla aplica y su impacto
     */
    ResultadoRegla evaluar(ContextoEvaluacion contexto, NivelRiesgo nivelActual);
}
