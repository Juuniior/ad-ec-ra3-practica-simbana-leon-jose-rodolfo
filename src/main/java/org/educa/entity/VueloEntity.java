package org.educa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "vuelos")
public class VueloEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vuelo")
    private Integer idVuelo;
    @Column(name = "num_vuelo")
    private String numVuelo;
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_origen")
    private AeropuertoEntity origen;
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_destino")
    private AeropuertoEntity destino;
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_avion")
    private AvionEntity avion;
    @Column(name = "fec_salida")
    private LocalDateTime fecSalida;
    @Column(name = "fec_llegada")
    private LocalDateTime fecLlegada;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoVuelo estado;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "asignacion_tripulacion",
            joinColumns = @JoinColumn(name = "id_vuelo"),
            inverseJoinColumns = @JoinColumn(name = "id_empleado"))
    private List<TripulanteEntity> tripulacion = new ArrayList<>();
}
