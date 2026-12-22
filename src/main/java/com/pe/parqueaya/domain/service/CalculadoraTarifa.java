package com.pe.parqueaya.domain.service;

import java.math.BigDecimal;

/** Tarifa de ParqueaYa: 15 minutos de cortesia, S/ 4.00 por hora o fraccion y tope de S/ 30.00. */
public class CalculadoraTarifa {

    static final long MINUTOS_CORTESIA = 15;
    static final BigDecimal TARIFA_HORA = new BigDecimal("4.00");
    static final BigDecimal TOPE = new BigDecimal("30.00");

    public BigDecimal calcular(long minutos) {
        // TODO RN-3: devuelve el monto a cobrar con 2 decimales
        //  - hasta MINUTOS_CORTESIA minutos (inclusive): 0.00
        //  - despues: TARIFA_HORA por cada hora o fraccion (16 min = 1 hora, 61 min = 2 horas)
        //  - nunca mas que TOPE
        //  - minutos negativos: IllegalArgumentException
        throw new UnsupportedOperationException("RN-3 pendiente: CalculadoraTarifa.calcular");
    }
}
