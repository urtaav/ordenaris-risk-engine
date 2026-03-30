package com.ordenaris.risk.impl;

import com.ordenaris.risk.model.VerificacionLegal;
import com.ordenaris.risk.provider.VerificacionLegalProvider;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementación en memoria del VerificacionLegalProvider.
 * En producción consultaría registros judiciales, RUPA o padrón de embargos.
 */
public class MockVerificacionLegalProvider implements VerificacionLegalProvider {

    private final Map<String, VerificacionLegal> catalogo = new HashMap<>();

    public void registrar(String empresaId, boolean juicioMercantilActivo, boolean tieneEmbargosODemandas) {
        catalogo.put(empresaId, new VerificacionLegal(juicioMercantilActivo, tieneEmbargosODemandas));
    }

    @Override
    public VerificacionLegal verificar(String empresaId) {
        VerificacionLegal verificacion = catalogo.get(empresaId);
        if (verificacion == null) {
            throw new IllegalArgumentException("Empresa no encontrada en MockVerificacionLegalProvider: " + empresaId);
        }
        return verificacion;
    }
}
