package com.ordenaris.risk.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Datos de entrada que el cliente envía al motor de riesgo
public class SolicitudCredito {

    private final String empresaId;
    private final BigDecimal montoSolicitado;
    private final ProductoFinanciero productoFinanciero;
    private final LocalDate fechaSolicitud;

    public SolicitudCredito(String empresaId,
                            BigDecimal montoSolicitado,
                            ProductoFinanciero productoFinanciero,
                            LocalDate fechaSolicitud) {
        if (empresaId == null || empresaId.isBlank()) {
            throw new IllegalArgumentException("empresaId no puede ser nulo o vacío");
        }
        if (montoSolicitado == null || montoSolicitado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("montoSolicitado debe ser mayor a cero");
        }
        if (productoFinanciero == null) {
            throw new IllegalArgumentException("productoFinanciero es requerido");
        }
        if (fechaSolicitud == null) {
            throw new IllegalArgumentException("fechaSolicitud es requerida");
        }
        this.empresaId = empresaId;
        this.montoSolicitado = montoSolicitado;
        this.productoFinanciero = productoFinanciero;
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getEmpresaId() { return empresaId; }
    public BigDecimal getMontoSolicitado() { return montoSolicitado; }
    public ProductoFinanciero getProductoFinanciero() { return productoFinanciero; }
    public LocalDate getFechaSolicitud() { return fechaSolicitud; }
}
