package com.hotel.view;

import com.hotel.model.Cliente;
import com.hotel.model.Extra;
import com.hotel.model.Reserva;
import com.hotel.service.ClientService;
import com.hotel.service.HotelService;
import com.hotel.service.ReservaService;
import com.hotel.utils.ConsoleCleaner;
import com.hotel.utils.ConsoleWriter;
import com.hotel.utils.Prompt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuClientes implements Menu {
  private final Prompt prompt = new Prompt();
  private final ConsoleWriter writer = ConsoleWriter.getWriter();
  private final ClientService service = new ClientService(HotelService.getInstance());
  private final ReservaService reservaService = new ReservaService();

  public void showMenu() {
    while (true) {
      this.printMenu();
      int option = this.prompt.requestInt("Elige una opción:");

      switch (option) {
        case 1:
          ConsoleCleaner.clean();
          this.showClients();
          ConsoleCleaner.clean();
          break;
        case 2:
          ConsoleCleaner.clean();
          this.registerClient();
          ConsoleCleaner.clean();
          break;
        case 3:
          ConsoleCleaner.clean();
          this.findClient();
          ConsoleCleaner.clean();
          break;
        case 0:
          ConsoleCleaner.clean();
          return;
        default:
          ConsoleCleaner.clean();
          System.out.println("Opción no válida, elige una opción disponible en la lista.");
          prompt.waitForEnter();
          break;
      }
    }
  }

  private void printMenu() {
    ConsoleCleaner.clean();
    writer.printTitle("Gestión de Clientes", true);
    writer.printContent("1. Listar clientes registrados.");
    writer.printContent("2. Agregar nuevo cliente.");
    writer.printContent("3. Consultar cliente.");
    writer.printContent("");
    writer.printContent("0. Salir.");
    writer.printLineBelow(true);
  }

  private void showClients() {
    List<Cliente> clients = service.getClients();
    writer.printTitle("Lista de clientes registrados", true);

    for (int i = 0; i < clients.size(); i++) {
      Cliente client = clients.get(i);
      writer.printContent((i + 1) + ". " + client.getFullName());
    }

    writer.printLineBelow(true);
    prompt.waitForEnter();
  }

  private void registerClient() {
    Cliente cliente = new Cliente();

    writer.printTitle("Registro de nuevo cliente", false);
    String dni;
    while (true) {
      dni = prompt.requestText("Ingrese el DNI del cliente:");
      if (dni.isEmpty()) {
        writer.printTitle("El DNI no puede estar vacío.");
      } else {
        Optional<Cliente> existingClient = service.findClientByDni(dni);
        if (existingClient.isPresent()) {
          writer.printTitle("Ya existe un cliente con el mismo DNI registrado.");
          prompt.waitForEnter();
          ConsoleCleaner.clean();
          printClientDetails(existingClient.get());
          prompt.waitForEnter();
          return;
        }
        break;
      }
    }
    String nombre = prompt.requestText("Ingrese el nombre del cliente:");
    String apellido = prompt.requestText("Ingrese el apellido del cliente:");
    String email = prompt.requestText("Ingrese el email del cliente (opcional):");

    cliente.setNames(nombre);
    cliente.setLastnames(apellido);
    cliente.setDni(dni);
    cliente.setEmail(email);
    if (!service.addClient(cliente)) {
      writer.printTitle("Ya existe un cliente registrado con ese DNI.");
    }

  }

  private void findClient() {
    writer.printTitle("Buscar cliente", false);
    writer.printContent("1. Buscar por DNI.");
    writer.printContent("2. Buscar por nombre.");
    writer.printContent("0. Volver.");
    writer.printLineBelow(true);

    int searchOption = prompt.requestInt("Seleccione cómo desea buscar:");
    if (searchOption == 0) {
      return;
    }

    List<Cliente> clients;
    if (searchOption == 1) {
      String dni = prompt.requestText("Ingrese el DNI del cliente a consultar:");
      clients = service.findClientsByDni(dni);
    } else if (searchOption == 2) {
      String clientName = prompt.requestText("Ingrese el nombre del cliente a consultar:");
      clients = service.findClients(clientName);
    } else {
      writer.printTitle("Opción no válida.");
      prompt.waitForEnter();
      return;
    }

    if (clients.isEmpty()) {
      writer.printTitle("Cliente no encontrado");
      prompt.waitForEnter();
      return;
    }

    Cliente client;
    if (clients.size() == 1) {
      client = clients.getFirst();
    } else {
      writer.printTitle("Coincidencias encontradas: " + clients.size(), true);
      for (Cliente match : clients) {
        writer.printContent(match.getFullName() + " — DNI: "
            + (match.getDni() != null ? match.getDni() : "No registrado"));
      }
      writer.printLineBelow(true);

      String dni = prompt.requestText("Ingrese el DNI del cliente que desea consultar:");
      List<Cliente> selectedClients = new ArrayList<>();
      for (Cliente match : clients) {
        if (match.getDni() != null && match.getDni().trim().equalsIgnoreCase(dni.trim())) {
          selectedClients.add(match);
        }
      }

      if (selectedClients.size() != 1) {
        writer.printTitle(selectedClients.isEmpty()
            ? "No se encontró una coincidencia con ese DNI."
            : "El DNI corresponde a más de un cliente.");
        prompt.waitForEnter();
        return;
      }
      client = selectedClients.getFirst();
    }

    printClientDetails(client);
    writer.printTopLine();
    writer.printContent("1. Modificar datos del cliente.");
    writer.printContent("2. Eliminar cliente.");
    writer.printContent("0. Retroceder.");
    writer.printLineBelow(true);

    int action = prompt.requestInt("Seleccione una acción:");
    if (action == 1) {
      updateClient(client);
    } else if (action == 2) {
      deleteClient(client);
    } else if (action == 0) {
      prompt.waitForEnter();
    } else {
      writer.printTitle("Opción no válida.");
      prompt.waitForEnter();
    }
  }

  private void printClientDetails(Cliente client) {
    String email = (client.getEmail().isEmpty())
      ? "<No registrado>"
      : client.getEmail();
    writer.printTitle("Datos del cliente", true);
    writer.printContent("Nombre: " + client.getNames());
    writer.printContent("Apellido: " + client.getLastnames());
    writer.printContent("Email: " + email);
    writer.printContent("DNI: " + (client.getDni() != null ? client.getDni() : "No registrado"));
    writer.printContent("Reservas:");
    boolean hasReservations = false;
    for (Reserva reserva : reservaService.getReservas()) {
      Cliente reservationClient = reserva.getCliente();
      if (reservationClient != null && (reservationClient == client
          || client.getId() != null && client.getId().equals(reservationClient.getId()))) {
        writer.printContent("- " + reserva.getId());
        hasReservations = true;
      }
    }
    if (!hasReservations) {
      writer.printContent("Ninguna registrada.");
    }
    writer.printLineBelow(true);
  }

  private void updateClient(Cliente cliente) {
    writer.printTitle("Actualizar cliente", false);
    ConsoleCleaner.clean();
    writer.printTitle("Datos del cliente", true);
    writer.printContent("Nombre: " + cliente.getNames());
    writer.printContent("Apellido: " + cliente.getLastnames());
    writer.printContent("Email: " + cliente.getEmail());
    writer.printContent("DNI: " + cliente.getDni());
    writer.printLineBelow(true);

    boolean isConfirmed = prompt.requestConfirmation("¿Desea continuar con la actualización?");
    if (!isConfirmed) {
      writer.printTitle("Actualización cancelada.");
      prompt.waitForEnter();
      return;
    }
    ConsoleCleaner.clean();
    System.out.println("Nombres: " + cliente.getNames());
    String nombre = prompt.requestText("Ingrese el nuevo nombre (vacío para mantener):");

    ConsoleCleaner.clean();
    System.out.println("Apellidos: " + cliente.getLastnames());
    String apellido = prompt.requestText("Ingrese el nuevo apellido (vacío para mantener):");

    ConsoleCleaner.clean();
    System.out.println("Email: " + cliente.getEmail());
    String email = prompt.requestText("Ingrese el nuevo email (vacío para mantener):");

    cliente.setNames(!nombre.isEmpty() ? nombre : cliente.getNames());
    cliente.setLastnames(!apellido.isEmpty() ? apellido : cliente.getLastnames());
    cliente.setEmail(!email.isEmpty() ? email : cliente.getEmail());

    ConsoleCleaner.clean();

    boolean isSomePropertyUpdated = !nombre.isEmpty() || !apellido.isEmpty() || !email.isEmpty();

    writer.printTitle("Cliente actualizado exitosamente.", isSomePropertyUpdated);
    if (!nombre.isEmpty()) {
      writer.printContent("Nombre: " + nombre);
    }

    if (!apellido.isEmpty()) {
      writer.printContent("Apellido: " + apellido);
    }

    if (!email.isEmpty()) {
      writer.printContent("Email: " + email);
    }

    if (isSomePropertyUpdated) {
      writer.printLineBelow(true);
    }

    prompt.waitForEnter();
  }

  private void deleteClient(Cliente c) {
    writer.printTitle("Eliminar cliente", false);
    writer.printTitle("Cliente: " + c.getFullName());
    List<Reserva> pendingReservations = new ArrayList<>();
    for (Reserva reserva : reservaService.getReservas()) {
      if (!reserva.isFinalized() && belongsToClient(reserva, c)) {
        pendingReservations.add(reserva);
      }
    }

    if (pendingReservations.isEmpty()) {
      boolean isConfirmed = prompt.requestConfirmation("¿Está seguro de que desea eliminar al cliente?");
      if (!isConfirmed) {
        writer.printTitle("Eliminación cancelada.");
        prompt.waitForEnter();
        return;
      }
    } else {
      for (Reserva reserva : pendingReservations) {
        if (reserva.getHabitacion() == null) {
          writer.printTitle("No se puede eliminar al cliente porque una reserva pendiente no tiene habitación asignada.");
          prompt.waitForEnter();
          return;
        }
      }

      for (Reserva reserva : pendingReservations) {
        printReservationBilling(reserva);
      }

      boolean paymentConfirmed = prompt.requestConfirmation(
          "¿Confirma el pago de todas las reservas pendientes y desea proceder con la eliminación?");
      if (!paymentConfirmed) {
        writer.printTitle("Pago no confirmado. Eliminación cancelada.");
        prompt.waitForEnter();
        return;
      }

      for (Reserva reserva : pendingReservations) {
        reservaService.completeReserva(reserva);
      }
    }

    service.deleteClient(c);

    writer.printTitle("Cliente eliminado con éxito.");
    prompt.waitForEnter();
  }

  private boolean belongsToClient(Reserva reserva, Cliente client) {
    Cliente reservationClient = reserva.getCliente();
    return reservationClient != null && (reservationClient == client
        || client.getId() != null && client.getId().equals(reservationClient.getId()));
  }

  private void printReservationBilling(Reserva reserva) {
    writer.printTitle("Datos de facturación", true);
    writer.printContent("Identificador: " + reserva.getId());
    writer.printContent("Habitación: " + reserva.getHabitacion().getRoomID());
    writer.printContent("Días de reserva: " + reserva.getCantidadDias());
    writer.printContent("Precio de habitación por día: " + String.format("%.2f", reserva.getHabitacion().getPrice()));
    writer.printContent("Subtotal de habitación: "
        + String.format("%.2f", reserva.getHabitacion().getPrice() * reserva.getCantidadDias()));
    if (reserva.getExtras().isEmpty()) {
      writer.printContent("Extras: Ninguno");
    } else {
      writer.printContent("Extras:");
      for (Extra extra : reserva.getExtras()) {
        writer.printContent("- " + extra.name() + " (" + String.format("%.2f", extra.price()) + ")");
      }
    }
    writer.printContent("Total de extras: " + String.format("%.2f", reserva.getTotalExtras()));
    writer.printContent("Monto total: " + String.format("%.2f", reserva.getTotal()));
    writer.printLineBelow(true);
  }
}
