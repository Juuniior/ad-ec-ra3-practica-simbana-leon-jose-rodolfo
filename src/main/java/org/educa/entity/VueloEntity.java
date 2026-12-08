package org.educa.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VueloEntity {

    private Integer idVuelo;
    private String numVuelo;
    private AeropuertoEntity origen;
    private AeropuertoEntity destino;
    private AvionEntity avion;
    private LocalDateTime fecSalida;
    private LocalDateTime fecLlegada;
    private EstadoVuelo estado;
    private List<TripulanteEntity> tripulacion = new ArrayList<>();
}
