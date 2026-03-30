package com.ordenaris.risk.model;

// Agrupación de todos los datos necesarios para evaluar una regla.
// Se construye una sola vez por solicitud y se pasa a cada regla.
public class ContextoEvaluacion {

    private final SolicitudCredito solicitud;
    private final DatosContables datosContables;
    private final HistorialPagos historialPagos;
    private final VerificacionLegal verificacionLegal;

    public ContextoEvaluacion(SolicitudCredito solicitud,
                               DatosContables datosContables,
                               HistorialPagos historialPagos,
                               VerificacionLegal verificacionLegal) {
        this.solicitud = solicitud;
        this.datosContables = datosContables;
        this.historialPagos = historialPagos;
        this.verificacionLegal = verificacionLegal;
    }

    public SolicitudCredito getSolicitud() { return solicitud; }
    public DatosContables getDatosContables() { return datosContables; }
    public HistorialPagos getHistorialPagos() { return historialPagos; }
    public VerificacionLegal getVerificacionLegal() { return verificacionLegal; }
}
