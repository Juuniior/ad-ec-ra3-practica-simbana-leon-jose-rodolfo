package org.educa.service;

import org.educa.dao.VueloDAO;
import org.educa.dao.VueloDAOImpl;
import org.educa.entity.AeropuertoEntity;
import org.educa.entity.VueloEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;

public class VueloService {

    private static final BigDecimal PRECIO_MINUTO = new BigDecimal("0.75");

    private final VueloDAO vueloDAO = new VueloDAOImpl();

    /**
     * Llama al DAO y busca los vuelos no cancelados que salen de un aeropuerto.
     * @param origen aeropuerto de origen de los vuelos.
     * @return lista de vuelos ordenados por fecha de salida.
     */
    public List<VueloEntity> findByOrigen(AeropuertoEntity origen) {
        return vueloDAO.findNoCanceladosByOrigen(origen);
    }


    /**
     * Calcula el precio base de un vuelo según su duración en minutos.
     * @param vuelo vuelo del cual se va a calcular el precio base.
     * @return precio base del vuelo redondeado a 2 decimales.
     */
    public BigDecimal getPrecioBase(VueloEntity vuelo) {
        long minutos = Duration.between(vuelo.getFecSalida(), vuelo.getFecLlegada()).toMinutes();
        return PRECIO_MINUTO.multiply(BigDecimal.valueOf(minutos)).setScale(2, RoundingMode.HALF_UP);
    }
}
