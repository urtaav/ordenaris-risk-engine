package com.ordenaris.risk.provider;

import com.ordenaris.risk.model.VerificacionLegal;

// Contrato para obtener el estado legal de una empresa.
// Puede conectarse a registros judiciales, RUPA, padrón de embargos, etc.
public interface VerificacionLegalProvider {

    /**
     * Obtiene la situación legal vigente de la empresa.
     *
     * @param empresaId identificador único de la empresa
     * @return estado legal con juicios mercantiles y embargos activos
     */
    VerificacionLegal verificar(String empresaId);
}
