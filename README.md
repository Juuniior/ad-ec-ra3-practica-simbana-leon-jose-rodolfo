# Sistema de reservas de vuelos con Hibernate

Programa de consola en Java para hacer reservas de vuelos contra una base de datos PostgreSQL usando Hibernate. 
Permite buscar o dar de alta un cliente y ver sus reservas anteriores, elegir el aeropuerto de origen y el vuelo, 
añadir uno o varios pasajeros con su asiento, calcular el precio de cada billete y guardar la reserva confirmada.

## Entidades y configuración

- En cada entidad he puesto `@Entity`, `@Table` y `@Column` con los nombres de las tablas y columnas del esquema 
  `gestion_vuelos`. Los ids son `@GeneratedValue(strategy = GenerationType.IDENTITY)` porque en la base de datos son 
  columnas `IDENTITY`.
- Los enums (`EstadoReserva`, `EstadoVuelo`, `ClaseAsiento`, `RolTripulante`) van con `@Enumerated(EnumType.STRING)`, 
  para que se guarde el nombre y no el número.
- Las relaciones son:
    - Cliente → reservas: `@OneToMany(mappedBy = "cliente")`.
    - Reserva → pasajeros y pasajero → billetes: `@OneToMany` con `cascade = CascadeType.ALL`, para que se guarden solos 
      al guardar la reserva.
    - Vuelo → tripulación: `@ManyToMany` con `@JoinTable` sobre la tabla `asignacion_tripulacion`.
    - El resto (origen, destino, avión, asiento...) son `@ManyToOne` con `FetchType.LAZY`.
- En los `@ManyToOne` he puesto `@ToString.Exclude` y `@EqualsAndHashCode.Exclude`. Como uso `@Data` de Lombok y las 
  relaciones van en los dos sentidos, si no se excluyen el `toString()` del cliente llama al de la reserva y el de la 
  reserva al del cliente, y así sin parar hasta que da un `StackOverflowError`.
- Todas las entidades están añadidas con `<mapping class="..."/>` en el `hibernate.cfg.xml`.

## 1. Buscar el cliente y ver sus reservas

Lo primero que hace el programa es pedir un DNI.

- **`ClienteService.findByDNI`**: llama a `ClienteDAO.findByDni`, que busca el cliente por su DNI. Si no lo encuentra 
  devuelve `null` y el `Main` pide los datos para darlo de alta.
- El problema aquí es que el `Main` recorre las reservas y sus pasajeros cuando la sesión de Hibernate ya está cerrada, 
  y como las relaciones son `LAZY` daría una `LazyInitializationException`. Para evitarlo, en el DAO hago dos consultas 
  con la misma sesión abierta:
    1. Una con `LEFT JOIN FETCH c.reservas` para traer el cliente con sus reservas.
    2. Otra con `LEFT JOIN FETCH r.pasajeros` para cargar los pasajeros de todas esas reservas.
       No lo hago en una sola consulta porque Hibernate no deja hacer `JOIN FETCH` de dos `List` a la vez 
       (da `MultipleBagFetchException`). Así son solo dos consultas en vez de una por cada reserva.
- **`ClienteService.saveCliente`**: guarda el cliente nuevo con `session.persist()` dentro de una transacción. Al hacer 
  el `persist` Hibernate ya le pone el id que genera la base de datos, así que luego la reserva se puede guardar sin 
  problema.

## 2. Aeropuertos, vuelos y precio base

- **`AeropuertoService.findAll`**: devuelve todos los aeropuertos ordenados por id para que el usuario elija desde cuál 
  sale.
- **`VueloService.findByOrigen`**: busca los vuelos que salen del aeropuerto elegido, que no estén `CANCELADO` y 
  ordenados por la fecha de salida. En la misma consulta hago `JOIN FETCH` del destino, del avión y de la tripulación, 
  porque el `Main` los usa después de cerrar la sesión. Pongo `DISTINCT` para que no salga el mismo vuelo repetido una 
  vez por cada tripulante.
- **`VueloService.getPrecioBase`**: el precio base es el número de minutos que dura el vuelo multiplicado por 0,75 €. 
  Los minutos los calculo con `Duration.between` entre la fecha de salida y la de llegada. Uso `BigDecimal` porque es 
  dinero y así no hay problemas con los decimales.
  Por ejemplo, el IB3450 dura 130 minutos, así que su precio base es 97,50 €.

## 3. Asientos libres

- **`AsientoService.findDisponibles`**: saca los asientos del avión que hace ese vuelo y que todavía no tienen billete. 
  Para saberlo uso un `NOT EXISTS` que mira si ya hay un billete para ese asiento en ese vuelo. Hay que filtrar por 
  vuelo y no solo por avión, porque un mismo avión hace varios vuelos y un asiento puede estar ocupado en uno y libre en 
  otro.
- La tabla `asientos` no tiene columna de suplemento, por eso en la entidad el atributo `suplemento` es `@Transient` y 
  se lo pongo en el servicio según la clase del asiento:
    - Turista: 0 €
    - Premium Economy: 35 €
    - Business: 120 €
    - First: 250 €

## 4. Pasajeros, precio y guardar la reserva

- **`BilleteService.calculatePrecio`**: calcula el precio de cada billete en este orden:
    1. Precio base del vuelo + suplemento del asiento.
    2. Si el pasajero tiene menos de 12 años el día del vuelo, se le quita un 20 %. La edad la calculo con 
       `Period.between` entre la fecha de nacimiento y la fecha de salida del vuelo, no la de hoy.
    3. Si el cliente tiene más de 3 reservas previas, se le quita otro 10 % sobre el precio que ya lleva el descuento 
       anterior.
    4. Al final se redondea a 2 decimales.

  Por ejemplo: IB3450 en Business = 97,50 + 120 = 217,50 €. Si es un niño, 174,00 €. Si además el 
  cliente tiene más de 3 reservas, 156,60 €.

Para guardar la reserva, en **`ReservaService.save`**:

1. Genero el código con `ReservaUtils` y compruebo en la base de datos que no existe ya. Si existe, se genera otro.
2. Le pongo a la reserva la fecha actual y el estado `CONFIRMADA`.
3. Recorro los pasajeros y les pongo su reserva, y a cada billete su pasajero. Esto hace falta porque el lado que 
   guarda la clave ajena es el `@ManyToOne`, y si no se rellena se intentaría guardar el pasajero sin `id_reserva`.
4. Llamo a `ReservaDAO.save`, que abre una sesión, empieza la transacción y hace un solo `session.persist(reserva)`. 
   Por el `cascade` se guardan también los pasajeros y los billetes.
5. Si todo va bien, `commit()`. Si falla cualquier inserción, `rollback()` y no queda nada guardado.

---

## Pruebas

- Buscar un cliente que ya existe y ver que salen sus reservas con el número de pasajeros.
- Meter un DNI nuevo y comprobar que se crea el cliente y se guarda la reserva.
- Comprobar que los vuelos cancelados no salen y que cada vuelo enseña su tripulación.
- Comprobar que los asientos que ya están vendidos no salen en la lista, y que el asiento que elige un pasajero no le 
  sale al siguiente.
- Comprobar los precios con un adulto, con un niño y con un cliente con más de 3 reservas.
- Meter dos pasajeros con el mismo DNI en la misma reserva para que falle el guardado, y comprobar en la base de datos 
  que no se ha guardado ni la reserva ni ningún pasajero, o sea, que el rollback funciona.
  que no se ha guardado ni la reserva ni ningún pasajero, o sea, que el rollback funciona.
