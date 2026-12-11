package org.educa.service;

import org.educa.dao.ReservaDAO;
import org.educa.dao.ReservaDAOImpl;
import org.educa.entity.BilleteEntity;
import org.educa.entity.EstadoReserva;
import org.educa.entity.PasajeroEntity;
import org.educa.entity.ReservaEntity;
import org.educa.util.ReservaUtils;

import java.time.LocalDateTime;

public class ReservaService {

    private final ReservaDAO reservaDAO = new ReservaDAOImpl();

    /**
     * Llama al DAO y guarda una reserva junto con sus pasajeros y billetes.
     * Genera un código único para la reserva y le asigna la fecha actual y el estado CONFIRMADA.
     * @param reserva objeto ReservaEntity con los datos de la reserva y sus pasajeros.
     */
    public void save(ReservaEntity reserva) {
        String codigo;
        do {
            codigo = ReservaUtils.generarCodigoReserva();
        } while (reservaDAO.existsByCodigo(codigo));

        reserva.setCodReserva(codigo);
        reserva.setFecReserva(LocalDateTime.now());
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        for (PasajeroEntity pasajero : reserva.getPasajeros()) {
            pasajero.setReserva(reserva);
            for (BilleteEntity billete : pasajero.getBilletes()) {
                billete.setPasajero(pasajero);
            }
        }

        reservaDAO.save(reserva);
        reserva.getCliente().getReservas().add(reserva);
    }
}
