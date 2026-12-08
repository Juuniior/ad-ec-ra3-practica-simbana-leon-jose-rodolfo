package org.educa;

import org.educa.entity.*;
import org.educa.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter formatterHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            // Servicios
            ClienteService clienteService = new ClienteService();
            ReservaService reservaService = new ReservaService();
            BilleteService billeteService = new BilleteService();
            AeropuertoService aeropuertoService = new AeropuertoService();
            VueloService vueloService = new VueloService();
            AsientoService asientoService = new AsientoService();

            System.out.println("===== SISTEMA DE RESERVAS DE VUELOS =====");

            // === 1. Solicitar DNI ===
            System.out.print("Introduce el DNI del cliente: ");
            String dni = sc.nextLine().trim();

            ClienteEntity cliente = clienteService.findByDNI(dni);

            if (cliente == null) {
                System.out.println("Cliente no encontrado. Procedemos a registrarlo.");

                cliente = new ClienteEntity();
                cliente.setDni(dni);
                System.out.print("Nombre: ");
                cliente.setNombre(sc.nextLine().trim());
                System.out.print("Primer apellido: ");
                cliente.setPrimerApellido(sc.nextLine().trim());
                System.out.print("Segundo apellido: ");
                cliente.setSegundoApellido(sc.nextLine().trim());
                System.out.print("Email: ");
                cliente.setEmail(sc.nextLine().trim());
                System.out.print("Teléfono: ");
                cliente.setTelefono(sc.nextLine().trim());

                clienteService.saveCliente(cliente);
                System.out.println("Cliente registrado correctamente.");
            } else {
                System.out.println("\nCliente encontrado: " + cliente.getNombre() + " " + cliente.getPrimerApellido() +
                        " " + cliente.getSegundoApellido());
                System.out.println("Mostrando reservas previas...");

                if (cliente.getReservas().isEmpty()) {
                    System.out.println("No tiene reservas previas.");
                } else {
                    for (ReservaEntity r : cliente.getReservas()) {
                        System.out.println(" - Reserva " + r.getCodReserva() +
                                " | Fecha: " + r.getFecReserva().format(formatterHora) +
                                " | Estado: " + r.getEstado() +
                                " | Pasajeros: " + r.getPasajeros().size());
                    }
                }
            }
            int numReservasPrevias = cliente.getReservas().size();

            // === 2. Proceso de nueva reserva ===
            System.out.println("\n=== NUEVA RESERVA ===");

            // === Selección de aeropuerto de origen ===
            System.out.println("\nSeleccione el aeropuerto de origen:");
            List<AeropuertoEntity> aeropuertos = aeropuertoService.findAll();
            for (int i = 0; i < aeropuertos.size(); i++) {
                AeropuertoEntity a = aeropuertos.get(i);
                System.out.println((i + 1) + ". " + a.getCodIata() + " - " + a.getNombre() + " (" + a.getCiudad() + ")");
            }
            int opcAeropuerto = leerOpcion(sc, aeropuertos.size());
            AeropuertoEntity origen = aeropuertos.get(opcAeropuerto - 1);

            // === Vuelos disponibles ===
            List<VueloEntity> vuelos = vueloService.findByOrigen(origen);
            if (vuelos.isEmpty()) {
                System.out.println("\nNo hay vuelos disponibles desde " + origen.getCiudad() + ".");
                return;
            }
            System.out.println("\nVuelos disponibles desde " + origen.getCiudad() + ":");
            for (int i = 0; i < vuelos.size(); i++) {
                VueloEntity v = vuelos.get(i);
                System.out.println((i + 1) + ". " + v.getNumVuelo() + " " + origen.getCodIata() + " -> " +
                        v.getDestino().getCodIata() + " (" + v.getDestino().getCiudad() + ") | Salida: " +
                        v.getFecSalida().format(formatterHora) + " | Llegada: " + v.getFecLlegada().format(formatterHora) +
                        " (" + vueloService.getPrecioBase(v) + "€) \nTripulación:");
                for (TripulanteEntity tripulante : v.getTripulacion()) {
                    System.out.println("\t " + tripulante.getRol() + ": " + tripulante.getNombre() + " " +
                            tripulante.getPrimerApellido());
                }
            }
            int opcVuelo = leerOpcion(sc, vuelos.size());
            VueloEntity vuelo = vuelos.get(opcVuelo - 1);

            // === 3. Asientos disponibles ===
            List<AsientoEntity> asientos = asientoService.findDisponibles(vuelo);
            if (asientos.isEmpty()) {
                System.out.println("\nEl vuelo " + vuelo.getNumVuelo() + " está completo.");
                return;
            }

            // === 4. Pasajeros: cada uno con su asiento y su billete ===
            ReservaEntity reserva = new ReservaEntity();
            reserva.setCliente(cliente);
            boolean otroPasajero;
            do {
                System.out.println("\n=== PASAJERO " + (reserva.getPasajeros().size() + 1) + " ===");
                PasajeroEntity pasajero = leerPasajero(sc, cliente, formatter);

                System.out.println("\nSeleccione el asiento:");
                for (int i = 0; i < asientos.size(); i++) {
                    AsientoEntity asiento = asientos.get(i);
                    System.out.println((i + 1) + ". " + asiento.getCodAsiento() + " - " + asiento.getClase() +
                            " (+" + asiento.getSuplemento() + "€)");
                }
                int opcAsiento = leerOpcion(sc, asientos.size());
                // El asiento elegido deja de estar disponible para el resto de pasajeros de la reserva
                AsientoEntity asiento = asientos.remove(opcAsiento - 1);

                BilleteEntity billete = new BilleteEntity();
                billete.setPasajero(pasajero);
                billete.setVuelo(vuelo);
                billete.setAsiento(asiento);
                billeteService.calculatePrecio(billete, numReservasPrevias);

                pasajero.getBilletes().add(billete);
                reserva.getPasajeros().add(pasajero);

                otroPasajero = false;
                if (!asientos.isEmpty()) {
                    System.out.println("¿Desea añadir otro pasajero? (y/n)");
                    otroPasajero = "y".equalsIgnoreCase(sc.nextLine().trim());
                }
            } while (otroPasajero);

            // === Mostrar resumen ===
            System.out.println("\n=== RESUMEN DE LA RESERVA ===");
            System.out.println("Cliente: " + cliente.getNombre() + " " + cliente.getPrimerApellido());
            System.out.println("Vuelo: " + vuelo.getNumVuelo() + " " + origen.getCiudad() + " -> " +
                    vuelo.getDestino().getCiudad() + " (" + vuelo.getFecSalida().format(formatterHora) + ")");
            BigDecimal total = BigDecimal.ZERO;
            for (PasajeroEntity pasajero : reserva.getPasajeros()) {
                BilleteEntity billete = pasajero.getBilletes().get(0);
                System.out.println(" - " + pasajero.getNombre() + " " + pasajero.getPrimerApellido() +
                        " | Asiento: " + billete.getAsiento().getCodAsiento() + " - " + billete.getAsiento().getClase() +
                        " | Precio: " + billete.getPrecio() + "€");
                total = total.add(billete.getPrecio());
            }
            System.out.println("Precio total: " + total + "€");

            System.out.println("¿Desea confirmar la reserva? (y/n)");
            String confirm = sc.nextLine();
            if ("y".equalsIgnoreCase(confirm)) {
                // === Guardar reserva (con sus pasajeros y billetes) ===
                reservaService.save(reserva);
                System.out.println("\n✅ Reserva " + reserva.getCodReserva() +
                        " registrada correctamente. Gracias por volar con nosotros.");
            } else {
                System.out.println("\n✖️ Reserva cancelada. Gracias por usar nuestro sistema.");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // === MÉTODOS AUXILIARES ===

    private static PasajeroEntity leerPasajero(Scanner sc, ClienteEntity cliente, DateTimeFormatter formatter) {
        PasajeroEntity pasajero = new PasajeroEntity();
        System.out.print("DNI del pasajero: ");
        pasajero.setDni(sc.nextLine().trim());
        if (pasajero.getDni().equalsIgnoreCase(cliente.getDni())) {
            // El cliente viaja: se reutilizan sus datos
            pasajero.setNombre(cliente.getNombre());
            pasajero.setPrimerApellido(cliente.getPrimerApellido());
            pasajero.setSegundoApellido(cliente.getSegundoApellido());
            pasajero.setEmail(cliente.getEmail());
            pasajero.setTelefono(cliente.getTelefono());
        } else {
            System.out.print("Nombre: ");
            pasajero.setNombre(sc.nextLine().trim());
            System.out.print("Primer apellido: ");
            pasajero.setPrimerApellido(sc.nextLine().trim());
            System.out.print("Segundo apellido: ");
            pasajero.setSegundoApellido(sc.nextLine().trim());
            System.out.print("Email: ");
            pasajero.setEmail(sc.nextLine().trim());
            System.out.print("Teléfono: ");
            pasajero.setTelefono(sc.nextLine().trim());
        }
        LocalDate fecNac;
        do {
            fecNac = leerFecha(sc, "Introduce la fecha de nacimiento del pasajero (dd/MM/yyyy): ", formatter);
            if (!fecNac.isBefore(LocalDate.now())) {
                System.out.println("❌ La fecha de nacimiento debe ser anterior al día de hoy.");
            }
        } while (!fecNac.isBefore(LocalDate.now()));
        pasajero.setFecNac(fecNac);
        return pasajero;
    }

    private static int leerOpcion(Scanner sc, int max) {
        int opcion = -1;
        while (opcion == -1) {
            System.out.println("Opción: ");
            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
                if (opcion < 1 || opcion > max) {
                    System.out.println("⚠️ Debe introducir un número entre " + 1 + " y " + max + ".");
                    opcion = -1;
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Valor inválido. Introduce un número.");
                opcion = -1;
            }
        }
        return opcion;
    }

    private static LocalDate leerFecha(Scanner sc, String mensaje, DateTimeFormatter formatter) {
        while (true) {
            System.out.println(mensaje);
            try {
                return LocalDate.parse(sc.nextLine().trim(), formatter);
            } catch (Exception e) {
                System.out.println("⚠️  Formato inválido. Usa el formato dd/MM/yyyy.");
            }
        }
    }
}
