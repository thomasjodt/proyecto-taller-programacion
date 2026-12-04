package com.hotel.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Reserva {
  private final UUID id = UUID.randomUUID();
  private Cliente cliente;
  private Habitacion habitacion;
  private List<Extra> extras;
  private int cantidadDias;
  private boolean isFinalized;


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

  public UUID getId() {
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

  public void setHabitacion(Habitacion habitacion) {
    this.habitacion = habitacion;
  }

  public List<Extra> getExtras() {
    return extras;
  }

  public void setExtras(List<Extra> extras) {
    this.extras = extras;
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
