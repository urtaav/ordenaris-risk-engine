package com.ordenaris.risk.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Snapshot contable de una empresa en un momento dado
public class DatosContables {

    private final BigDecimal ventasPromedioMensual;
    private final BigDecimal pasivos;
    private final BigDecimal activos;
    private final LocalDate fechaConstitucion; // para detectar empresas nuevas

    public DatosContables(BigDecimal ventasPromedioMensual,
                          BigDecimal pasivos,
                          BigDecimal activos,
                          LocalDate fechaConstitucion) {
        this.ventasPromedioMensual = ventasPromedioMensual;
        this.pasivos = pasivos;
        this.activos = activos;
        this.fechaConstitucion = fechaConstitucion;
    }

    public BigDecimal getVentasPromedioMensual() { return ventasPromedioMensual; }
    public BigDecimal getPasivos() { return pasivos; }
    public BigDecimal getActivos() { return activos; }
    public LocalDate getFechaConstitucion() { return fechaConstitucion; }
}
