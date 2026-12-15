
package com.payclear.informes;

import java.math.BigDecimal;

/**
 *
 * @author Equipo PayClear
 */


public class ResumenCategoriaDTO {

    private final String categoria;
    private final BigDecimal totalImporte;

    public ResumenCategoriaDTO(String categoria, BigDecimal totalImporte) {
        this.categoria = categoria;
        this.totalImporte = totalImporte;
    }

    public String getCategoria() {
        return categoria;
    }

    public BigDecimal getTotalImporte() {
        return totalImporte;
    }
}