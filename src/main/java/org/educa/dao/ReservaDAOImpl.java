package org.educa.dao;

import org.educa.configuration.HibernateConfiguration;
import org.educa.entity.ReservaEntity;
import org.hibernate.Session;

public class ReservaDAOImpl implements ReservaDAO {

    /**
     * Comprueba si ya existe una reserva con el código indicado.
     * @param codReserva código de reserva que se quiere comprobar.
     * @return true si ya existe una reserva con ese código y false si no.
     */
    @Override
    public boolean existsByCodigo(String codReserva) {
        try (Session session = HibernateConfiguration.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT r.idReserva FROM ReservaEntity r WHERE r.codReserva = :codigo", Integer.class)
                    .setParameter("codigo", codReserva)
                    .setMaxResults(1)
                    .uniqueResult() != null;
        }
    }

    /**
     * Guarda una reserva junto con sus pasajeros y billetes en la base de datos.
     * Los pasajeros y billetes se guardan en cascada dentro de una única transacción,
     * por lo que si falla cualquier inserción no se guarda nada.
     * @param reserva objeto ReservaEntity con los datos de la reserva, sus pasajeros y sus billetes.
     */
    @Override
    public void save(ReservaEntity reserva) {
        try (Session session = HibernateConfiguration.getSessionFactory().openSession()) {
            session.beginTransaction();
            try {
                session.persist(reserva);
            } catch (Exception e) {
                session.getTransaction().rollback();
                throw e;
            }
            session.getTransaction().commit();
        }
    }
}
