package com.ordenaris.risk.provider;

import com.ordenaris.risk.model.HistorialPagos;

// Contrato para obtener el historial de comportamiento de pagos de una empresa.
// Puede conectarse a buró de crédito, registros internos de Ordenaris, etc.
public interface HistorialPagosProvider {

    /**
     * Recupera el historial de pagos de la empresa indicada.
     *
     * @param empresaId identificador único de la empresa
     * @return historial con días de deuda vencida y comportamiento de los últimos 12 pagos
     */
    HistorialPagos obtenerHistorial(String empresaId);
}
