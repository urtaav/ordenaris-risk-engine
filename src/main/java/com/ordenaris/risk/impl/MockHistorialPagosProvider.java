package com.ordenaris.risk.impl;

import com.ordenaris.risk.model.HistorialPagos;
import com.ordenaris.risk.provider.HistorialPagosProvider;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementación en memoria del HistorialPagosProvider.
 * En producción se conectaría al buró de crédito o a la base interna de Ordenaris.
 */
public class MockHistorialPagosProvider implements HistorialPagosProvider {

    private final Map<String, HistorialPagos> catalogo = new HashMap<>();

    public void registrar(String empresaId, int diasDeudaVencida, boolean ultimos12PagosEnTiempo) {
        catalogo.put(empresaId, new HistorialPagos(diasDeudaVencida, ultimos12PagosEnTiempo));
    }

    @Override
    public HistorialPagos obtenerHistorial(String empresaId) {
        HistorialPagos historial = catalogo.get(empresaId);
        if (historial == null) {
            throw new IllegalArgumentException("Empresa no encontrada en MockHistorialPagosProvider: " + empresaId);
        }
        return historial;
    }
}
