package org.educa.service;

import org.educa.dao.AeropuertoDAO;
import org.educa.dao.AeropuertoDAOImpl;
import org.educa.entity.AeropuertoEntity;

import java.util.List;

public class AeropuertoService {

    private final AeropuertoDAO aeropuertoDAO = new AeropuertoDAOImpl();

    /**
     * Llama al DAO y obtiene todos los aeropuertos.
     * @return lista con todos los aeropuertos.
     */
    public List<AeropuertoEntity> findAll() {
        return aeropuertoDAO.findAll();
    }
}
