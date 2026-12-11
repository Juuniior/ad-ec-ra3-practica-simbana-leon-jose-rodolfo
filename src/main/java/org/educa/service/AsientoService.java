package org.educa.service;

import org.educa.dao.AsientoDAO;
import org.educa.dao.AsientoDAOImpl;
import org.educa.entity.AsientoEntity;
import org.educa.entity.ClaseAsiento;
import org.educa.entity.VueloEntity;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class AsientoService {

    private static final Map<ClaseAsiento, BigDecimal> SUPLEMENTOS = new EnumMap<>(ClaseAsiento.class);

    static {
        SUPLEMENTOS.put(ClaseAsiento.TURISTA, new BigDecimal("0.00"));
        SUPLEMENTOS.put(ClaseAsiento.PREMIUM_ECONOMY, new BigDecimal("35.00"));
        SUPLEMENTOS.put(ClaseAsiento.BUSINESS, new BigDecimal("120.00"));
        SUPLEMENTOS.put(ClaseAsiento.FIRST, new BigDecimal("250.00"));
    }

    private final AsientoDAO asientoDAO = new AsientoDAOImpl();

    /**
     * Llama al DAO, busca los asientos libres de un vuelo y les asigna el suplemento según su clase.
     * @param vuelo vuelo del cual se quieren buscar los asientos libres.
     * @return lista de asientos libres con su suplemento.
     */
    public List<AsientoEntity> findDisponibles(VueloEntity vuelo) {
        List<AsientoEntity> asientos = asientoDAO.findLibresByVuelo(vuelo);
        for (AsientoEntity asiento : asientos) {
            asiento.setSuplemento(SUPLEMENTOS.get(asiento.getClase()));
        }
        return asientos;
    }
}
