package org.educa.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BilleteEntity {

    private Integer idBillete;
    private PasajeroEntity pasajero;
    private VueloEntity vuelo;
    private AsientoEntity asiento;
    private BigDecimal precio;
}
