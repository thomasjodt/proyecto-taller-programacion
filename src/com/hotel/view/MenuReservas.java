package com.hotel.view;

import com.hotel.model.Cliente;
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
    ConsoleCleaner.clean();
  }

  private void modifyReservation() {}

  private void consultReservation() {
    writer.printTitle("Consultar reserva", false);
    String dni = prompt.requestText("Ingrese el DNI del cliente:").trim();
    ArrayList<Reserva> foundReservations = new ArrayList<>();

    for (Reserva reserva : reservas.getReservas()) {
      if (reserva.getCliente() != null && reserva.getCliente().getDni() != null
          && reserva.getCliente().getDni().equalsIgnoreCase(dni)) {
        foundReservations.add(reserva);
      }
    }

    if (foundReservations.isEmpty()) {
      writer.printTitle("No se encontraron reservas para el DNI " + dni + ".");
      prompt.waitForEnter();
      return;
    }

    writer.printTitle("Reservas encontradas: " + foundReservations.size(), true);
    for (int i = 0; i < foundReservations.size(); i++) {
      Reserva reserva = foundReservations.get(i);
      Habitacion habitacion = reserva.getHabitacion();

      writer.printContent("Reserva " + (i + 1));
      writer.printContent("Cliente: " + reserva.getCliente().getFullName());
      writer.printContent("DNI: " + reserva.getCliente().getDni());
      writer.printContent("Habitación: " + habitacion.getRoomID());
      writer.printContent("Tipo: " + (reserva.isEsSuite() ? "Suite" : "Estándar"));
      writer.printContent("Días: " + reserva.getCantidadDias());
      writer.printContent("Total: " + String.format("%.2f", reserva.getTotal()));
      if (i < foundReservations.size() - 1) {
        writer.printLineBelow(false);
      }
    }
    writer.printLineBelow(true);
    prompt.waitForEnter();
  }

  private void finishReservation() {}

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
