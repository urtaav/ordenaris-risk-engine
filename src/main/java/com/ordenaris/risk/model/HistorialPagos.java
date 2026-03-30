package com.ordenaris.risk.model;

// Comportamiento histórico de pagos de una empresa con sus acreedores
public class HistorialPagos {

    // Días de la deuda vencida más antigua (0 si no tiene deuda vencida)
    private final int diasDeudaVencida;

    // true si los últimos 12 pagos fueron a tiempo y sin refinanciamiento
    private final boolean ultimos12PagosEnTiempo;

    public HistorialPagos(int diasDeudaVencida, boolean ultimos12PagosEnTiempo) {
        this.diasDeudaVencida = diasDeudaVencida;
        this.ultimos12PagosEnTiempo = ultimos12PagosEnTiempo;
    }

    public int getDiasDeudaVencida() { return diasDeudaVencida; }
    public boolean isUltimos12PagosEnTiempo() { return ultimos12PagosEnTiempo; }
}
