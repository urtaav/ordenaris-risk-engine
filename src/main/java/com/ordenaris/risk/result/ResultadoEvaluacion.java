package com.ordenaris.risk.result;

import com.ordenaris.risk.model.NivelRiesgo;

import java.util.Collections;
import java.util.List;

// Respuesta completa del motor: nivel de riesgo, reglas evaluadas y motivo determinante
public class ResultadoEvaluacion {

    private final NivelRiesgo nivelRiesgo;
    private final List<ResultadoRegla> reglasEvaluadas;
    private final String motivoFinal; // regla o combinación que determinó el resultado

    public ResultadoEvaluacion(NivelRiesgo nivelRiesgo,
                                List<ResultadoRegla> reglasEvaluadas,
                                String motivoFinal) {
        this.nivelRiesgo = nivelRiesgo;
        this.reglasEvaluadas = Collections.unmodifiableList(reglasEvaluadas);
        this.motivoFinal = motivoFinal;
    }

    public NivelRiesgo getNivelRiesgo() { return nivelRiesgo; }
    public List<ResultadoRegla> getReglasEvaluadas() { return reglasEvaluadas; }
    public String getMotivoFinal() { return motivoFinal; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RESULTADO DE EVALUACIÓN ===\n");
        sb.append("Nivel de Riesgo : ").append(nivelRiesgo).append("\n");
        sb.append("Motivo Final    : ").append(motivoFinal).append("\n");
        sb.append("Reglas Evaluadas:\n");
        for (ResultadoRegla r : reglasEvaluadas) {
            sb.append("  ").append(r).append("\n");
        }
        return sb.toString();
    }
}
