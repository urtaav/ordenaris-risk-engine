package com.ordenaris.risk.model;

// Situación legal vigente de una empresa ante autoridades y terceros
public class VerificacionLegal {

    // true si existe al menos un juicio mercantil activo contra la empresa
    private final boolean juicioMercantilActivo;

    // true si hay embargos o demandas adicionales registradas
    private final boolean tieneEmbargosODemandas;

    public VerificacionLegal(boolean juicioMercantilActivo, boolean tieneEmbargosODemandas) {
        this.juicioMercantilActivo = juicioMercantilActivo;
        this.tieneEmbargosODemandas = tieneEmbargosODemandas;
    }

    public boolean isJuicioMercantilActivo() { return juicioMercantilActivo; }
    public boolean isTieneEmbargosODemandas() { return tieneEmbargosODemandas; }
}
