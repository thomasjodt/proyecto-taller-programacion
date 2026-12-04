package com.hotel.service;

import com.hotel.model.Reserva;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

public class ReservaService {
  private final HotelService service = HotelService.getInstance();

  public ArrayList<Reserva> getReservas() {
    return service.reservas;
  }

  public void addReserva(Reserva reserva) {
    service.reservas.add(reserva);
  }

  public Optional<Reserva> findReservaById(UUID id) {
    for (Reserva reserva : service.reservas) {
      if (reserva.getId().equals(id)) {
        return Optional.of(reserva);
      }
    }
    return Optional.empty();
  }

  public void cancelReservation() {
    // TODO: Implement cancelReservation method
    throw new UnsupportedOperationException("Method not implemented");
  }

  public void completeReserva(Reserva reserva) {
    if (reserva == null || !service.reservas.contains(reserva)) {
      throw new IllegalArgumentException("La reserva no está registrada.");
    }

    reserva.updateReservationStatus();
    if (reserva.getHabitacion() != null) {
      reserva.getHabitacion().setAvailable(true);
    }
  }
}
