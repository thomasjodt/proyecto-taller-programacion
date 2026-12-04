package com.hotel.utils;

import com.hotel.model.Cliente;
import com.hotel.model.Extra;
import com.hotel.model.Habitacion;
import com.hotel.model.HabitacionEstandar;
import com.hotel.model.Reserva;
import com.hotel.model.Suite;
import com.hotel.service.ClientService;
import com.hotel.service.HotelService;
import com.hotel.service.ReservaService;
import com.hotel.service.RoomService;

import java.util.ArrayList;

public class DummyDataGenerator {
  private static final HotelService service = HotelService.getInstance();
  private static final RoomService roomService = new RoomService(service);
  private static final ClientService clientService = new ClientService(service);
  private static final ReservaService reservaService = new ReservaService();

  public static void fillClients() {
    clientService.addClient(new Cliente("John", "Doe", "", "05948372"));
    clientService.addClient(new Cliente("Mateo", "Quispe", "", "12345678"));
    clientService.addClient(new Cliente("Lucía", "Mamani", "", "21365476"));
    clientService.addClient(new Cliente("Carlos", "Huamán", "", "09876543"));
    clientService.addClient(new Cliente("Sofía", "Mendoza", "", "675876435"));
    clientService.addClient(new Cliente("Diego", "Torres", "", "12432176"));
    clientService.addClient(new Cliente("Valentina", "Flores", "", "01983218"));
    clientService.addClient(new Cliente("Gabriel", "Rojas", "", "67584839"));
    clientService.addClient(new Cliente("Camila", "Castillo", "", "01928374"));
    clientService.addClient(new Cliente("Alejandro", "Vargas", "", "78901234"));
  }

  public static void fillRooms(int floors, int amountPerFloor) {
    for (int i = 1; i <= floors; i++) {
      for (int j = 1; j <= amountPerFloor; j++) {
        if (j == 10) {
          roomService.addRoom(new Suite(i, j, true));
        }
        else {
          roomService.addRoom(new HabitacionEstandar(i, j, true));
        }
      }
    }
  }

  public static void fillReservations() {
    if (!service.reservas.isEmpty()) {
      return;
    }

    ArrayList<Habitacion> availableRooms = roomService.getAvailableRooms();
    int reservationCount = Math.min(5, Math.min(clientService.getClients().size(), availableRooms.size()));
    int[] reservationDays = {2, 3, 1, 4, 2};

    for (int i = 0; i < reservationCount; i++) {
      Habitacion room = availableRooms.get(i);
      Reserva reservation = new Reserva(clientService.getClients().get(i), room);
      reservation.setCantidadDias(reservationDays[i]);

      switch (i) {
        case 0:
          reservation.getExtras().add(new Extra("Desayuno", 5));
          reservation.getExtras().add(new Extra("Estacionamiento", 10));
          break;
        case 1:
          reservation.getExtras().add(new Extra("Spa", 25));
          break;
        case 3:
          reservation.getExtras().add(new Extra("Desayuno", 5));
          reservation.getExtras().add(new Extra("Lavandería", 15));
          break;
        case 4:
          reservation.getExtras().add(new Extra("Traslado al aeropuerto", 20));
          break;
        default:
          break;
      }

      room.setAvailable(false);
      reservaService.addReserva(reservation);
    }
  }
}
