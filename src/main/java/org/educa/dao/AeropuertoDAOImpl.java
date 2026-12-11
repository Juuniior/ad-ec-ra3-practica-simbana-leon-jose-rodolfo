package org.educa.dao;

import org.educa.configuration.HibernateConfiguration;
import org.educa.entity.AeropuertoEntity;
import org.hibernate.Session;

import java.util.List;

public class AeropuertoDAOImpl implements AeropuertoDAO {

    /**
     * Busca todos los aeropuertos de la base de datos ordenados por su id.
     * @return lista con todos los aeropuertos.
     */
    @Override
    public List<AeropuertoEntity> findAll() {
        try (Session session = HibernateConfiguration.getSessionFactory().openSession()) {
            return session.createQuery("FROM AeropuertoEntity a ORDER BY a.idAeropuerto", AeropuertoEntity.class)
                    .list();
        }
    }
}
