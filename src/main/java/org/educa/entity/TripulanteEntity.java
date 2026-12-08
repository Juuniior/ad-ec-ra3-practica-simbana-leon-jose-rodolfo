package org.educa.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TripulanteEntity {

    private Integer idEmpleado;
    private String licencia;
    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private RolTripulante rol;
}
