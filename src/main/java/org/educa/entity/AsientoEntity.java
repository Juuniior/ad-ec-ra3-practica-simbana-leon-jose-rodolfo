package org.educa.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsientoEntity {

    private Integer idAsiento;
    private AvionEntity avion;
    private String codAsiento;
    private ClaseAsiento clase;
    private BigDecimal suplemento;
}
