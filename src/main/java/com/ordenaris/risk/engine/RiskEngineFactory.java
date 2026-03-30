package com.ordenaris.risk.engine;

import com.ordenaris.risk.provider.DatosContablesProvider;
import com.ordenaris.risk.provider.HistorialPagosProvider;
import com.ordenaris.risk.provider.VerificacionLegalProvider;
import com.ordenaris.risk.rules.ReglaAltaSolicitudVsVentas;
import com.ordenaris.risk.rules.ReglaDemandaLegalAbierta;
import com.ordenaris.risk.rules.ReglaDeudaActiva;
import com.ordenaris.risk.rules.ReglaEmpresaNueva;
import com.ordenaris.risk.rules.ReglaHistorialExcelente;
import com.ordenaris.risk.rules.ReglaProductoEstricto;
import com.ordenaris.risk.rules.ReglaRiesgo;

import java.util.Arrays;
import java.util.List;

/**
 * Ensambla el motor con la configuración estándar de Ordenaris.
 *
 * Orden de reglas (importa para las modificadoras):
 *   1. Deuda Activa       -> veto inmediato (RECHAZADO)
 *   2. Alta Solicitud     -> establece ALTO si monto excede 8x ventas
 *   3. Empresa Nueva      -> garantiza mínimo MEDIO
 *   4. Demanda Legal      -> establece ALTO si hay juicio mercantil
 *   5. Historial Excelente-> baja un nivel (se aplica sobre el acumulado anterior)
 *   6. Producto Estricto  -> sube un nivel si es arrendamiento
 */
public class RiskEngineFactory {

    // Crea el motor con los proveedores inyectados y las 6 reglas en orden estándar
    public static OrdenarisRiskEngine crearMotorEstandar(
            DatosContablesProvider datosContablesProvider,
            HistorialPagosProvider historialPagosProvider,
            VerificacionLegalProvider verificacionLegalProvider) {

        List<ReglaRiesgo> reglas = Arrays.asList(
                new ReglaDeudaActiva(),
                new ReglaAltaSolicitudVsVentas(),
                new ReglaEmpresaNueva(),
                new ReglaDemandaLegalAbierta(),
                new ReglaHistorialExcelente(),
                new ReglaProductoEstricto()
        );

        return new OrdenarisRiskEngine(
                datosContablesProvider,
                historialPagosProvider,
                verificacionLegalProvider,
                reglas
        );
    }
}
