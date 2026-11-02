package com.hotel.view;

import com.hotel.utils.ConsoleCleaner;
import com.hotel.utils.ConsoleWriter;
import com.hotel.utils.Prompt;

public class MenuReservas implements Menu {
  private final Prompt prompt = new Prompt();
  private final ConsoleWriter writer = ConsoleWriter.getWriter();

  public void showMenu() {
    while (true) {
      printMenu();

      int option = prompt.requestInt("Seleccione una opción del menú: ");
      switch (option) {
        case 1:
          ConsoleCleaner.clean();
          createReservation();
          ConsoleCleaner.clean();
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

  private void createReservation() {}
  private void modifyReservation() {}
  private void consultReservation() {}
  private void finishReservation() {}
}
