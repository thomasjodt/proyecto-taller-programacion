package com.hotel.view;

import com.hotel.model.Cliente;
import com.hotel.model.Extra;
import com.hotel.model.Habitacion;
import com.hotel.model.Reserva;
import com.hotel.service.ClientService;
import com.hotel.service.HotelService;
import com.hotel.service.ReservaService;
import com.hotel.service.RoomService;
import com.hotel.utils.ConsoleCleaner;
import com.hotel.utils.ConsoleWriter;
import com.hotel.utils.Prompt;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

public class MenuReservas implements Menu {
  private final Prompt prompt = new Prompt();
  private final ConsoleWriter writer = ConsoleWriter.getWriter();

  private final ClientService clientes = new ClientService(HotelService.getInstance());
  private final RoomService habitaciones = new RoomService(HotelService.getInstance());
  private final ReservaService reservas = new ReservaService();

  public void showMenu() {
    while (true) {
      printMenu();

      int option = prompt.requestInt("Seleccione una opción del menú: ");
      switch (option) {
        case 1:
          createReservation();
          break;
        case 2:
          ConsoleCleaner.clean();
          modifyReservation();
          ConsoleCleaner.clean();
          break;
        case 3:
          ConsoleCleaner.clean();
          consultReservation();
          ConsoleCleaner.clean();
          break;
        case 4:
          ConsoleCleaner.clean();
          finishReservation();
          ConsoleCleaner.clean();
          break;
        case 0:
          return;
        default:
          System.out.println("Opción no válida, inténtelo de nuevo.");
          prompt.waitForEnter();
          ConsoleCleaner.clean();
      }
    }
  }

  private void printMenu() {
    writer.printTitle("ADMINISTRAR RESERVAS", true);
    writer.printContent("1. Hacer una reserva.");
    writer.printContent("2. Modificar una reserva.");
    writer.printContent("3. Consultar una reserva.");
    writer.printContent("4. Finalizar una reserva.");
    writer.printContent("0. Volver al menú principal.");
    writer.printLineBelow(true);
  }

  private void createReservation() {
    ConsoleCleaner.clean();
    Cliente cliente = getCliente();

    if (cliente == null) {
      System.out.println("No se ha podido crear la reserva debido a que no se ha encontrado ningún cliente.");
      return;
    }

    writer.printTitle("Información del cliente", true);
    writer.printContent("Nombre: " + cliente.getFullName());
    writer.printContent("DNI: " + cliente.getDni());
    writer.printContent("Correo electrónico: " + (!cliente.getEmail().isEmpty() ? cliente.getEmail() : "<No registrado>"));
    writer.printLineBelow(true);

    Habitacion room = getHabitacion();

    if (room == null) {
      System.out.println("No hay habitaciones disponibles para reservar.");
      return;
    }

    Reserva reserva = new Reserva(cliente, room);
    room.setAvailable(false);

    boolean wantsMoreTime = prompt.requestConfirmation("¿Desea extender la estadía de su reservación?");

    if (wantsMoreTime) {
      int moreDays = prompt.requestInt("Ingrese la cantidad de días adicionales que desea reservar:");
      reserva.setCantidadDias(moreDays);
    }

    this.reservas.addReserva(reserva);
    writer.printTitle("Reserva creada", true);
    writer.printContent("Identificador: " + reserva.getId());
    writer.printLineBelow(true);
    prompt.waitForEnter();
  }

  private void modifyReservation() {
    writer.printTitle("Modificar reserva", true);
    ArrayList<Reserva> pendingReservations = new ArrayList<>();
    for (Reserva reserva : reservas.getReservas()) {
      if (!reserva.isFinalized()) {
        pendingReservations.add(reserva);
      }
    }

    if (pendingReservations.isEmpty()) {
      writer.printTitle("No hay reservas pendientes para modificar.");
      prompt.waitForEnter();
      return;
    }

    for (Reserva reserva : pendingReservations) {
      writer.printContent("Identificador: " + reserva.getId());
      writer.printContent("Cliente: " + (reserva.getCliente() != null ? reserva.getCliente().getFullName() : "No asignado"));
      writer.printContent("Habitación: " + (reserva.getHabitacion() != null ? reserva.getHabitacion().getRoomID() : "No asignada"));
      writer.printLineBelow(true);
    }

    String reservationId = prompt.requestText("Ingrese el identificador de la reserva que desea modificar:").trim();
    UUID id;
    try {
      id = UUID.fromString(reservationId);
    } catch (IllegalArgumentException e) {
      writer.printTitle("El identificador ingresado no es válido.");
      prompt.waitForEnter();
      return;
    }

    Optional<Reserva> reservation = reservas.findReservaById(id)
        .filter(reserva -> !reserva.isFinalized());
    if (reservation.isEmpty()) {
      writer.printTitle("No se encontró una reserva pendiente con ese identificador.");
      prompt.waitForEnter();
      return;
    }

    editReservation(reservation.get());
  }

  private void editReservation(Reserva reserva) {
    while (true) {
      writer.printTitle("Modificar reserva " + reserva.getId(), true);
      writer.printContent("Cliente: " + (reserva.getCliente() != null ? reserva.getCliente().getFullName() : "No asignado"));
      writer.printContent("DNI: " + (reserva.getCliente() != null ? reserva.getCliente().getDni() : "No asignado"));
      writer.printContent("Habitación: " + (reserva.getHabitacion() != null ? reserva.getHabitacion().getRoomID() : "No asignada"));
      writer.printContent("Días: " + reserva.getCantidadDias());
      printReservationExtras(reserva);
      writer.printContent("Total: " + String.format("%.2f", reserva.getTotal()));
      writer.printLineBelow(true);

      writer.printTopLine();
      writer.printContent("1. Cambiar cliente.");
      writer.printContent("2. Agregar extra.");
      writer.printContent("3. Quitar extra.");
      writer.printContent("4. Cambiar cantidad de días.");
      writer.printContent("0. Terminar modificación.");
      writer.printLineBelow(true);

      int option = prompt.requestInt("Seleccione una opción:");
      switch (option) {
        case 1:
          changeReservationClient(reserva);
          break;
        case 2:
          addReservationExtra(reserva);
          break;
        case 3:
          removeReservationExtra(reserva);
          break;
        case 4:
          changeReservationDays(reserva);
          break;
        case 0:
          return;
        default:
          System.out.println("Opción no válida.");
      }
    }
  }

  private void changeReservationClient(Reserva reserva) {
    String dni = prompt.requestText("Ingrese el DNI del cliente registrado que desea asignar:").trim();
    Optional<Cliente> cliente = clientes.getClients().stream()
        .filter(c -> c.getDni() != null && c.getDni().equalsIgnoreCase(dni))
        .findFirst();

    if (cliente.isEmpty()) {
      writer.printTitle("No se encontró un cliente registrado con ese DNI.");
      return;
    }

    reserva.setCliente(cliente.get());
    writer.printTitle("Cliente de la reserva actualizado: " + cliente.get().getFullName());
  }

  private void addReservationExtra(Reserva reserva) {
    String name = prompt.requestText("Ingrese el nombre del extra:").trim();
    if (name.isEmpty()) {
      writer.printTitle("El nombre del extra no puede estar vacío.");
      return;
    }

    double price;
    while (true) {
      String input = prompt.requestText("Ingrese el precio del extra:").trim();
      try {
        price = Double.parseDouble(input);
        if (Double.isFinite(price) && price >= 0) {
          break;
        }
      } catch (NumberFormatException ignored) {
      }
      System.out.println("Ingrese un precio válido mayor o igual a cero.");
    }

    reserva.getExtras().add(new Extra(name, price));
    writer.printTitle("Extra agregado a la reserva.");
  }

  private void removeReservationExtra(Reserva reserva) {
    if (reserva.getExtras().isEmpty()) {
      writer.printTitle("La reserva no tiene extras para quitar.");
      return;
    }

    writer.printTitle("Extras", true);
    for (int i = 0; i < reserva.getExtras().size(); i++) {
      Extra extra = reserva.getExtras().get(i);
      writer.printContent((i + 1) + ". " + extra.name() + " - " + String.format("%.2f", extra.price()));
    }
    writer.printLineBelow(true);

    int extraIndex = prompt.requestInt("Ingrese el número del extra que desea quitar:");
    if (extraIndex < 1 || extraIndex > reserva.getExtras().size()) {
      writer.printTitle("Número de extra no válido.");
      return;
    }

    Extra removedExtra = reserva.getExtras().remove(extraIndex - 1);
    writer.printTitle("Extra quitado: " + removedExtra.name());
  }

  private void changeReservationDays(Reserva reserva) {
    int days;
    do {
      days = prompt.requestInt("Ingrese la nueva cantidad de días (mínimo 1):");
      if (days < 1) {
        System.out.println("La cantidad de días debe ser al menos 1.");
      }
    } while (days < 1);

    reserva.setCantidadDias(days);
    writer.printTitle("Duración de la reserva actualizada.");
  }

  private void printReservationExtras(Reserva reserva) {
    if (reserva.getExtras().isEmpty()) {
      writer.printContent("Extras: Ninguno");
      return;
    }

    writer.printContent("Extras:");
    for (Extra extra : reserva.getExtras()) {
      writer.printContent("- " + extra.name() + " (" + String.format("%.2f", extra.price()) + ")");
    }
  }

  private void consultReservation() {
    writer.printTitle("Consultar reserva", false);
    ArrayList<Reserva> activeReservations = new ArrayList<>();
    for (Reserva reserva : reservas.getReservas()) {
      if (!reserva.isFinalized()) {
        activeReservations.add(reserva);
      }
    }

    if (activeReservations.isEmpty()) {
      writer.printTitle("No hay reservas pendientes para consultar.");
      prompt.waitForEnter();
      return;
    }

    writer.printTitle("Últimas reservas (más recientes primero)", true);
    int firstRecentReservation = Math.max(0, activeReservations.size() - 5);
    for (int i = activeReservations.size() - 1; i >= firstRecentReservation; i--) {
      printReservationSummary(activeReservations.get(i));
      if (i > firstRecentReservation) {
        writer.printLineBelow(false);
      }
    }
    writer.printLineBelow(true);

    writer.printTopLine();
    writer.printContent("1. Buscar por identificador.");
    writer.printContent("2. Buscar por DNI del cliente.");
    writer.printContent("0. Volver.");
    writer.printLineBelow(true);

    int searchOption = prompt.requestInt("Seleccione cómo desea consultar:");
    if (searchOption == 0) {
      return;
    }

    ArrayList<Reserva> foundReservations = new ArrayList<>();
    if (searchOption == 1) {
      String reservationId = prompt.requestText("Ingrese el identificador de la reserva:").trim();
      try {
        reservas.findReservaById(UUID.fromString(reservationId))
            .filter(reserva -> !reserva.isFinalized())
            .ifPresent(foundReservations::add);
      } catch (IllegalArgumentException e) {
        writer.printTitle("El identificador ingresado no es válido.");
        prompt.waitForEnter();
        return;
      }
    } else if (searchOption == 2) {
      String dni = prompt.requestText("Ingrese el DNI del cliente:").trim();
      for (Reserva reserva : activeReservations) {
        if (reserva.getCliente() != null && reserva.getCliente().getDni() != null
            && reserva.getCliente().getDni().equalsIgnoreCase(dni)) {
          foundReservations.add(reserva);
        }
      }
    } else {
      writer.printTitle("Opción no válida.");
      prompt.waitForEnter();
      return;
    }

    if (foundReservations.isEmpty()) {
      writer.printTitle("No se encontraron reservas para el criterio ingresado.");
      prompt.waitForEnter();
      return;
    }

    writer.printTitle("Reservas encontradas: " + foundReservations.size(), true);
    for (int i = 0; i < foundReservations.size(); i++) {
      printReservationDetails(foundReservations.get(i));
      if (i < foundReservations.size() - 1) {
        writer.printLineBelow(false);
      }
    }
    writer.printLineBelow(true);
    prompt.waitForEnter();
  }

  private void printReservationSummary(Reserva reserva) {
    Cliente cliente = reserva.getCliente();
    Habitacion habitacion = reserva.getHabitacion();
    writer.printContent("Identificador: " + reserva.getId());
    writer.printContent("Cliente: " + (cliente != null ? cliente.getFullName() : "No asignado"));
    writer.printContent("DNI: " + (cliente != null && cliente.getDni() != null ? cliente.getDni() : "No disponible"));
    writer.printContent("Habitación: " + (habitacion != null ? habitacion.getRoomID() : "No asignada"));
  }

  private void printReservationDetails(Reserva reserva) {
    Cliente cliente = reserva.getCliente();
    Habitacion habitacion = reserva.getHabitacion();
    writer.printContent("Identificador: " + reserva.getId());
    writer.printContent("Cliente: " + (cliente != null ? cliente.getFullName() : "No asignado"));
    writer.printContent("DNI: " + (cliente != null && cliente.getDni() != null ? cliente.getDni() : "No disponible"));
    writer.printContent("Habitación: " + (habitacion != null ? habitacion.getRoomID() : "No asignada"));
    writer.printContent("Tipo: " + (habitacion != null ? (reserva.isEsSuite() ? "Suite" : "Estándar") : "No disponible"));
    writer.printContent("Días: " + reserva.getCantidadDias());
    printReservationExtras(reserva);
    writer.printContent("Total: " + (habitacion != null ? String.format("%.2f", reserva.getTotal()) : "No disponible"));
  }

  private void finishReservation() {
    writer.printTitle("Finalizar reserva", true);
    ArrayList<Reserva> pendingReservations = new ArrayList<>();
    for (Reserva reserva : reservas.getReservas()) {
      if (!reserva.isFinalized()) {
        pendingReservations.add(reserva);
      }
    }

    if (pendingReservations.isEmpty()) {
      writer.printTitle("No hay reservas pendientes de finalizar.");
      prompt.waitForEnter();
      return;
    }

    for (Reserva reserva : pendingReservations) {
      printReservationSummary(reserva);
      writer.printLineBelow(true);
    }

    String reservationId = prompt.requestText("Ingrese el identificador de la reserva que desea finalizar:");
    UUID id;
    try {
      id = UUID.fromString(reservationId);
    } catch (IllegalArgumentException e) {
      writer.printTitle("El identificador ingresado no es válido.");
      prompt.waitForEnter();
      return;
    }

    Optional<Reserva> selectedReservation = reservas.findReservaById(id);
    if (selectedReservation.isEmpty()) {
      writer.printTitle("No se encontró una reserva con ese identificador.");
      prompt.waitForEnter();
      return;
    }

    Reserva reserva = selectedReservation.get();
    if (reserva.isFinalized()) {
      writer.printTitle("Esta reserva ya fue finalizada.");
      prompt.waitForEnter();
      return;
    }
    if (reserva.getHabitacion() == null) {
      writer.printTitle("No se puede finalizar la reserva porque no tiene una habitación asignada.");
      prompt.waitForEnter();
      return;
    }

    Habitacion habitacion = reserva.getHabitacion();
    double roomTotal = habitacion.getPrice() * reserva.getCantidadDias();
    writer.printTitle("Datos de facturación", true);
    writer.printContent("Días de reserva: " + reserva.getCantidadDias());
    writer.printContent("Precio de habitación por día: " + String.format("%.2f", habitacion.getPrice()));
    writer.printContent("Subtotal de habitación: " + String.format("%.2f", roomTotal));
    printReservationExtras(reserva);
    writer.printContent("Total de extras: " + String.format("%.2f", reserva.getTotalExtras()));
    writer.printContent("Monto total: " + String.format("%.2f", reserva.getTotal()));
    writer.printLineBelow(true);

    boolean confirmed = prompt.requestConfirmation("¿Confirma la facturación y desea proceder con la finalización?");
    if (!confirmed) {
      writer.printTitle("Finalización de la reserva cancelada.");
      prompt.waitForEnter();
      return;
    }

    reservas.completeReserva(reserva);
    writer.printTitle("Reserva finalizada correctamente.");
    prompt.waitForEnter();
  }

  private Cliente getCliente() {
    boolean isRegistered = prompt.requestConfirmation("¿Se encuentra registrado?");
    Cliente cliente = null;

    if (isRegistered) {
      int count = 0;
      do {
        count++;

        if (count > 3) {
          System.out.println("Se ha alcanzado el número máximo de intentos.");
          prompt.waitForEnter();
          break;
        }

        String id = prompt.requestText("Ingrese su DNI:");
        Optional<Cliente> c = clientes.findClientByDni(id);

        if (c.isPresent()) {
          cliente = c.get();
        }
      } while (cliente == null);
    }
    else {
      String nombre = prompt.requestText("Ingrese su nombre (solo nombres):");
      String apellidos = prompt.requestText("Ingrese sus apellidos:");
      String dni = prompt.requestText("Ingrese su DNI:");
      String email = prompt.requestText("Ingrese su correo electrónico:");

      Optional<Cliente> duplicado = clientes.findClientByDni(dni);
      if (duplicado.isPresent()) {
        Cliente c = duplicado.get();
        System.out.println("Ya existe un cliente registrado con el mismo DNI.");

        writer.printTitle("Información del cliente", true);
        writer.printContent("Nombre: " + c.getFullName());
        writer.printContent("DNI: " + c.getDni());
        writer.printContent("Correo electrónico: " + (!c.getEmail().isEmpty() ? c.getEmail() : "<No registrado>"));
        writer.printLineBelow(true);

        boolean wantsToReplace = prompt.requestConfirmation("¿Desea usar los datos del cliente existente?");
        if (wantsToReplace) cliente = c;
      }
      else {
        cliente = new Cliente(nombre, apellidos, email, dni);
        clientes.addClient(cliente);
      }
    }
    return cliente;
  }

  private Habitacion getHabitacion() {
    boolean isSuite = prompt.requestConfirmation("¿Desea reservar una habitación suite?");

    ArrayList<Habitacion> habitaciones;

    habitaciones = isSuite ? this.habitaciones.getSuiteRooms() : this.habitaciones.getAllRooms();

    boolean isUnavailable = habitaciones.stream().noneMatch(Habitacion::isAvailable);
    if (isUnavailable) {
      return null;
    }

    writer.printTitle("Habitaciones disponibles", true);
    StringBuilder b = new StringBuilder();
    for (Habitacion h : habitaciones) {
      b.append("[");
      b.append(h.isAvailable() ? h.getRoomID() : "    ");
      b.append("]");
      if (h.getNumber() == 10 && !isSuite) {
        writer.printContent(b.toString());
        b.setLength(0);
      }
    }
    writer.printContent(b.toString());
    writer.printLineBelow(true);
    System.out.println();

    String roomID;
    boolean isValidRoomID = false;
    Habitacion room = null;

    do {
      roomID = prompt.requestText("Ingrese el ID de la habitación que desea reservar:");
      Optional<Habitacion> selectedRoom = this.habitaciones.findByRoomID(roomID);
      if (selectedRoom.isPresent()) {
        if (habitaciones.contains(selectedRoom.get()) && selectedRoom.get().isAvailable()) {
          room = selectedRoom.get();
          isValidRoomID = true;
        }
      }
      System.out.println("La habitación ingresada no está disponible.");
    } while (!isValidRoomID);

    return room;
  }
}
