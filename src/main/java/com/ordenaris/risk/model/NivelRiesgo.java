package com.ordenaris.risk.model;

// Niveles de riesgo en orden ascendente de severidad (ordinal usado para comparaciones)
public enum NivelRiesgo {
    BAJO,
    MEDIO,
    ALTO,
    RECHAZADO;

    // Sube un nivel de riesgo sin sobrepasar RECHAZADO
    public NivelRiesgo subir() {
        NivelRiesgo[] values = values();
        int next = Math.min(this.ordinal() + 1, values.length - 1);
        return values[next];
    }

    // Baja un nivel de riesgo sin caer por debajo de BAJO
    public NivelRiesgo bajar() {
        NivelRiesgo[] values = values();
        int prev = Math.max(this.ordinal() - 1, 0);
        return values[prev];
    }

    // Devuelve el nivel más severo entre dos
    public NivelRiesgo max(NivelRiesgo otro) {
        return this.ordinal() >= otro.ordinal() ? this : otro;
    }
}
