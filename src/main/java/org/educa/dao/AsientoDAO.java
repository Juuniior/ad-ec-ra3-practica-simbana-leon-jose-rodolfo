package org.educa.dao;

import org.educa.entity.AsientoEntity;
import org.educa.entity.VueloEntity;

import java.util.List;

public interface AsientoDAO {
    List<AsientoEntity> findLibresByVuelo(VueloEntity vuelo);
}
