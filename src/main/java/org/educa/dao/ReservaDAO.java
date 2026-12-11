package org.educa.dao;

import org.educa.entity.ReservaEntity;

public interface ReservaDAO {
    boolean existsByCodigo(String codReserva);
    void save(ReservaEntity reserva);
}
