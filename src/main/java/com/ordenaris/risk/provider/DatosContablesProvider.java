package com.ordenaris.risk.provider;

import com.ordenaris.risk.model.DatosContables;

// Contrato para obtener información financiera/contable de una empresa.
// Puede conectarse a ERP, base de datos interna, SAT, etc.
public interface DatosContablesProvider {

    /**
     * Recupera los datos contables de la empresa indicada.
     *
     * @param empresaId identificador único de la empresa solicitante
     * @return objeto con ventas, pasivos, activos y fecha de constitución
     */
    DatosContables obtenerDatos(String empresaId);
}
