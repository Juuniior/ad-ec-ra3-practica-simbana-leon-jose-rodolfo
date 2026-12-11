package org.educa.dao;

import org.educa.configuration.HibernateConfiguration;
import org.educa.entity.AsientoEntity;
import org.educa.entity.VueloEntity;
import org.hibernate.Session;

import java.util.List;

public class AsientoDAOImpl implements AsientoDAO {

    /**
     * Busca los asientos del avión de un vuelo que todavía no tienen un billete vendido para ese vuelo.
     * @param vuelo vuelo del cual se quieren buscar los asientos libres.
     * @return lista de asientos libres ordenados por su id.
     */
    @Override
    public List<AsientoEntity> findLibresByVuelo(VueloEntity vuelo) {
        try (Session session = HibernateConfiguration.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT a FROM AsientoEntity a " +
                                    "WHERE a.avion = :avion " +
                                    "AND NOT EXISTS (SELECT b FROM BilleteEntity b " +
                                    "WHERE b.vuelo = :vuelo AND b.asiento = a) " +
                                    "ORDER BY a.idAsiento",
                            AsientoEntity.class)
                    .setParameter("avion", vuelo.getAvion())
                    .setParameter("vuelo", vuelo)
                    .list();
        }
    }
}
