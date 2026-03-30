package com.ordenaris.risk.result;

import com.ordenaris.risk.model.NivelRiesgo;

// Captura el veredicto de una regla específica tras su evaluación
public class ResultadoRegla {

    private final String nombreRegla;
    private final boolean aplicada;       // true si la condición de la regla se cumplió
    private final NivelRiesgo impacto;    // nivel resultante después de aplicar la regla (null si no aplica)
    private final String descripcion;     // mensaje legible para el usuario final

    public ResultadoRegla(String nombreRegla,
                          boolean aplicada,
                          NivelRiesgo impacto,
                          String descripcion) {
        this.nombreRegla = nombreRegla;
        this.aplicada = aplicada;
        this.impacto = impacto;
        this.descripcion = descripcion;
    }

    // Factoría: regla que no se activó (condición no cumplida)
    public static ResultadoRegla noAplicada(String nombreRegla, String descripcion) {
        return new ResultadoRegla(nombreRegla, false, null, descripcion);
    }

    public String getNombreRegla() { return nombreRegla; }
    public boolean isAplicada() { return aplicada; }
    public NivelRiesgo getImpacto() { return impacto; }
    public String getDescripcion() { return descripcion; }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s (%s)",
                aplicada ? "APLICA" : "NO APLICA",
                nombreRegla,
                impacto != null ? impacto : "-",
                descripcion);
    }
}
