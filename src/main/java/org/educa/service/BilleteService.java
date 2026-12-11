package org.educa.service;

import org.educa.entity.BilleteEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Period;

public class BilleteService {

    private static final int EDAD_INFANTIL = 12;
    private static final BigDecimal FACTOR_INFANTIL = new BigDecimal("0.80");
    private static final int MIN_RESERVAS_DESCUENTO = 3;
    private static final BigDecimal FACTOR_RESERVAS = new BigDecimal("0.90");

    private final VueloService vueloService = new VueloService();

    /**
     * Llama a VueloService y calcula el precio final de un billete aplicando los suplementos y descuentos correspondientes.
     * @param billete billete del cual se va a calcular el precio.
     * @param numReservas número de reservas previas del cliente.
     */
    public void calculatePrecio(BilleteEntity billete, int numReservas) {
        BigDecimal precio = vueloService.getPrecioBase(billete.getVuelo())
                .add(billete.getAsiento().getSuplemento());

        int edad = Period.between(billete.getPasajero().getFecNac(),
                billete.getVuelo().getFecSalida().toLocalDate()).getYears();
        if (edad < EDAD_INFANTIL) {
            precio = precio.multiply(FACTOR_INFANTIL);
        }
        if (numReservas > MIN_RESERVAS_DESCUENTO) {
            precio = precio.multiply(FACTOR_RESERVAS);
        }
        billete.setPrecio(precio.setScale(2, RoundingMode.HALF_UP));
    }
}
