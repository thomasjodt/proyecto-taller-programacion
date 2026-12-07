package com.hotel.view;

import com.hotel.model.Integrante;
import com.hotel.service.IntegranteService;
import com.hotel.utils.ConsoleCleaner;
import com.hotel.utils.ConsoleWriter;
import com.hotel.utils.Prompt;

import java.util.ArrayList;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Credits implements Menu {
  private final ConsoleWriter writer = ConsoleWriter.getWriter();
  private final Prompt prompt = new Prompt();
  private final IntegranteService service = new IntegranteService();

  public void showMenu() {
    ConsoleCleaner.clean();
    printCredits();
  }

  private void printCredits() {
    writer.printTopLine();
    writer.printContent("Créditos", true);
    writer.printContent("(Integrantes del grupo)", true);
    writer.printLineBelow(false);

    ArrayList<Integrante> integrantes = service.getIntegrantes();

    for (int i = 0; i < integrantes.size(); i++) {
      Integrante integrante = integrantes.get(i);
      String line = String.format("%d. %s (%s)", i + 1, integrante.getName(), integrante.getCode());
      writer.printContent(line);
    }
    writer.printLineBelow(true);

    boolean continueShowing = prompt.requestConfirmation("¿Deseas ver más acerca de un integrante?");

    if (continueShowing) {
      Pattern p = Pattern.compile("^[uU][0-9]{8}$");

      String nombre = prompt.requestText("Ingresa el nombre/código del integrante que deseas consultar: ");
      Matcher m = p.matcher(nombre);

      Optional<Integrante> integrante = (m.matches())
        ? service.getByCode(nombre)
        : service.getByName(nombre);

      if (integrante.isPresent()) {
        ConsoleCleaner.clean();
        writer.printTitle("Integrante encontrado", true);
        writer.printContent("Nombre: " + integrante.get().getName());
        writer.printContent("Código: " + integrante.get().getCode());
        writer.printContent("Carrera: " + integrante.get().getCareer());
        writer.printLineBelow(true);
      } else {
        ConsoleCleaner.clean();
        writer.printTitle("No se encontró ningún integrante con ese nombre.", false);
      }
      prompt.waitForEnter();
    }
  }
}
