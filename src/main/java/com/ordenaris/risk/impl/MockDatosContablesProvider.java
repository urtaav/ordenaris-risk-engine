package com.ordenaris.risk.impl;

import com.ordenaris.risk.model.DatosContables;
import com.ordenaris.risk.provider.DatosContablesProvider;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementación en memoria del DatosContablesProvider.
 * En producción se reemplazaría por una llamada a ERP, SAT o base de datos interna.
 * Permite registrar empresas con datos ficticios para demostración y pruebas.
 */
public class MockDatosContablesProvider implements DatosContablesProvider {

    // Mapa empresaId -> datos contables precargados
    private final Map<String, DatosContables> catalogo = new HashMap<>();

    // Registra una empresa en el catálogo interno del mock
    public void registrar(String empresaId,
                          BigDecimal ventasPromedioMensual,
                          BigDecimal pasivos,
                          BigDecimal activos,
                          LocalDate fechaConstitucion) {
        catalogo.put(empresaId, new DatosContables(ventasPromedioMensual, pasivos, activos, fechaConstitucion));
    }

    @Override
    public DatosContables obtenerDatos(String empresaId) {
        DatosContables datos = catalogo.get(empresaId);
        if (datos == null) {
            throw new IllegalArgumentException("Empresa no encontrada en MockDatosContablesProvider: " + empresaId);
        }
        return datos;
    }
}
