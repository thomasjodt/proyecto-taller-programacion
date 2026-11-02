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
        case 0:
          return;
        default:
          System.out.println("Opción no válida, inténtelo de nuevo.");
          prompt.waitForEnter();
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
}
