package com.hotel.service;

import com.hotel.model.Reserva;

import java.util.ArrayList;

public class ReservaService {
  private final HotelService service = HotelService.getInstance();

  public ArrayList<Reserva> getReservas() {
    return service.reservas;
  }

  public void addReserva(Reserva reserva) {
    service.reservas.add(reserva);
  }

  public void cancelReservation() {
    // TODO: Implement cancelReservation method
    throw new UnsupportedOperationException("Method not implemented");
  }

  public void completeReserva() {
    // TODO: Implement cancelReservation method
    throw new UnsupportedOperationException("Method not implemented");
  }
}
