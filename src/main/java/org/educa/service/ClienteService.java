package org.educa.service;

import org.educa.dao.ClienteDAO;
import org.educa.dao.ClienteDAOImpl;
import org.educa.entity.ClienteEntity;

public class ClienteService {

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    /**
     * Llama al DAO y busca un cliente por su DNI junto con sus reservas.
     * @param dni DNI del cliente que se quiere buscar.
     * @return Cliente si se ha encontrado a uno con ese DNI y null si no.
     */
    public ClienteEntity findByDNI(String dni) {
        return clienteDAO.findByDni(dni);
    }


    /**
     * Llama al DAO y guarda un cliente nuevo en la base de datos.
     * @param cliente cliente que se desea guardar.
     */
    public void saveCliente(ClienteEntity cliente) {
        clienteDAO.save(cliente);
    }
}
