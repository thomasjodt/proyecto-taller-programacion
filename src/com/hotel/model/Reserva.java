package com.hotel.model;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Reserva {
  private static final String ID_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
  private static final SecureRandom RANDOM = new SecureRandom();
  private static final Set<String> GENERATED_IDS = new HashSet<>();

  private final String id = generateId();
  private Cliente cliente;
  private Habitacion habitacion;
  private final List<Extra> extras;
  private int cantidadDias;
  private boolean isFinalized;

  private static synchronized String generateId() {
    String id;
    do {
      StringBuilder code = new StringBuilder(6);
      for (int i = 0; i < 6; i++) {
        code.append(ID_CHARACTERS.charAt(RANDOM.nextInt(ID_CHARACTERS.length())));
      }
      id = code.toString();
    } while (!GENERATED_IDS.add(id));
    return id;
  }

  public Reserva() {
    this.cantidadDias = 1;
    this.isFinalized = false;
    this.extras = new ArrayList<>();
  }

  public Reserva(Cliente cliente, Habitacion habitacion) {
    this.cliente = cliente;
    this.habitacion = habitacion;
    this.extras = new ArrayList<>();
    this.cantidadDias = 1;
    this.isFinalized = false;
  }

  public String getId() {
    return id;
  }

  public Cliente getCliente() {
    return cliente;
  }

  public void setCliente(Cliente cliente) {
    this.cliente = cliente;
  }

  public Habitacion getHabitacion() {
    return habitacion;
  }

  public List<Extra> getExtras() {
    return extras;
  }

  public int getCantidadDias() {
    return cantidadDias;
  }

  public boolean isFinalized() {
    return isFinalized;
  }

  public void setCantidadDias(int cantidadDias) {
    this.cantidadDias = cantidadDias;
  }

  public boolean isEsSuite() {
    return this.habitacion.getNumber() == 10;
  }

  public double getTotalExtras() {
    return this.extras.stream().mapToDouble(Extra::price).sum();
  }

  public double getTotal() {
    return this.habitacion.getPrice() * this.cantidadDias + this.getTotalExtras();
  }

  public void updateReservationStatus() {
    this.isFinalized = true;
  }
}
