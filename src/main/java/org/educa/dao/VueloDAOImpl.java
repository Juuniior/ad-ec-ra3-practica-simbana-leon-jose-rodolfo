package org.educa.dao;

import org.educa.configuration.HibernateConfiguration;
import org.educa.entity.AeropuertoEntity;
import org.educa.entity.EstadoVuelo;
import org.educa.entity.VueloEntity;
import org.hibernate.Session;

import java.util.List;

public class VueloDAOImpl implements VueloDAO {

    /**
     * Busca los vuelos que salen de un aeropuerto y que no están cancelados, ordenados por fecha de salida.
     * Carga también el aeropuerto de destino, el avión y la tripulación de cada vuelo.
     * @param origen aeropuerto de origen de los vuelos.
     * @return lista de vuelos no cancelados que salen del aeropuerto indicado.
     */
    @Override
    public List<VueloEntity> findNoCanceladosByOrigen(AeropuertoEntity origen) {
        try (Session session = HibernateConfiguration.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT DISTINCT v FROM VueloEntity v " +
                                    "JOIN FETCH v.destino " +
                                    "JOIN FETCH v.avion " +
                                    "LEFT JOIN FETCH v.tripulacion " +
                                    "WHERE v.origen = :origen AND v.estado <> :cancelado " +
                                    "ORDER BY v.fecSalida",
                            VueloEntity.class)
                    .setParameter("origen", origen)
                    .setParameter("cancelado", EstadoVuelo.CANCELADO)
                    .list();
        }
    }
}
