package com.tuinmueble.servicio;

import java.math.BigDecimal;

/**
 * Filtros del catálogo de inmuebles. Los textos vacíos o nulos no filtran.
 *
 * @param texto           palabra a buscar en título o municipio
 * @param municipio       municipio exacto
 * @param tipo            casa, apartamento, finca, terreno o local
 * @param operacion       venta o arriendo
 * @param precioMaximo    precio tope (nulo = sin tope)
 * @param soloDisponibles true para ocultar vendidos, arrendados y reservados
 */
public record FiltroInmuebles(String texto, String municipio, String tipo, String operacion,
                              BigDecimal precioMaximo, boolean soloDisponibles) {

    /** Normaliza los valores para que la consulta nunca reciba nulos en los textos. */
    public FiltroInmuebles {
        texto = limpiar(texto);
        municipio = limpiar(municipio);
        tipo = limpiar(tipo);
        operacion = limpiar(operacion);
    }

    /** Filtro sin restricciones (todos los inmuebles). */
    public static FiltroInmuebles todos() {
        return new FiltroInmuebles("", "", "", "", null, false);
    }

    private static String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
