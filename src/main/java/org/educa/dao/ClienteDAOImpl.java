package org.educa.dao;

import org.educa.configuration.HibernateConfiguration;
import org.educa.entity.ClienteEntity;
import org.educa.entity.ReservaEntity;
import org.hibernate.Session;

public class ClienteDAOImpl implements ClienteDAO {

    /**
     * Busca un cliente por su DNI, cargando también sus reservas y los pasajeros de cada reserva,
     * para que se puedan recorrer después de cerrar la sesión de Hibernate.
     * @param dni DNI del cliente que se va a buscar en la base de datos.
     * @return Cliente si se ha encontrado a uno con ese DNI y null si no.
     */
    @Override
    public ClienteEntity findByDni(String dni) {
        try (Session session = HibernateConfiguration.getSessionFactory().openSession()) {
            ClienteEntity cliente = session.createQuery(
                            "SELECT c FROM ClienteEntity c LEFT JOIN FETCH c.reservas WHERE c.dni = :dni",
                            ClienteEntity.class)
                    .setParameter("dni", dni)
                    .uniqueResult();
            if (cliente != null && !cliente.getReservas().isEmpty()) {
                session.createQuery(
                                "SELECT DISTINCT r FROM ReservaEntity r LEFT JOIN FETCH r.pasajeros WHERE r.cliente = :cliente",
                                ReservaEntity.class)
                        .setParameter("cliente", cliente)
                        .list();
            }
            return cliente;
        }
    }

    /**
     * Guarda un cliente nuevo en la base de datos.
     * @param cliente Objeto ClienteEntity con los datos del cliente que se quieren guardar.
     */
    @Override
    public void save(ClienteEntity cliente) {
        try (Session session = HibernateConfiguration.getSessionFactory().openSession()) {
            session.beginTransaction();
            try {
                session.persist(cliente);
            } catch (Exception e) {
                session.getTransaction().rollback();
                throw e;
            }
            session.getTransaction().commit();
        }
    }
}
