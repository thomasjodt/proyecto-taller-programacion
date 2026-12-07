package com.hotel.service;

import java.util.ArrayList;
import java.util.Optional;

import com.hotel.model.Integrante;

public class IntegranteService {
  private final ArrayList<Integrante> integrantes = new ArrayList<>();

  public IntegranteService() {
    integrantes.add(new Integrante("Javier Orlando Diaz Torrealva", "U25312187", "Ingeniería de Software"));
    integrantes.add(new Integrante("Juan Arce Morales", "U12345678", "Ingeniería de Sistemas"));
    integrantes.add(new Integrante("Diego Antonio Alcázar Córdoba", "U12345678", "Ingeniería de Sistemas"));
    integrantes.add(new Integrante("Jaime Rafael Huamán", "U25319474", "Ingeniería de Software"));
    integrantes.add(new Integrante("Aidan Patrick Rosas Monteagudo", "U25326964", "Ingeniería de Software"));
  }

  public ArrayList<Integrante> getIntegrantes() {
    return integrantes;
  }

  public Optional<Integrante> getByName(String name) {
    for (Integrante integrante: integrantes) {
      if (integrante.getName().toLowerCase().contains(name.toLowerCase())) {
        return Optional.of(integrante);
      }
    }

    return Optional.empty();
  }

  public Optional<Integrante> getByCode(String code) {
    return integrantes.stream()
        .filter(integrante -> integrante.getCode().equals(code))
        .findFirst();
  }
}
