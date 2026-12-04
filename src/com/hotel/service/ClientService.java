package com.hotel.service;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import com.hotel.model.Cliente;

public class ClientService {
  private final HotelService service;

  public ClientService(HotelService service) {
    this.service = service;
  }

  public ArrayList<Cliente> getClients() {
    return this.service.clients;
  }

  public void addClient(Cliente client) {
    if (client.getId() == null) {
      client.setId(UUID.randomUUID());
    }
    this.service.clients.add(client);
  }

  public Optional<Cliente> findClient(String name) {
    for (Cliente client : this.service.clients) {
      if (client.getFullName().toLowerCase().contains(name.toLowerCase())) {
        return Optional.of(client);
      }
    }
    return Optional.empty();
  }

  public ArrayList<Cliente> findClients(String name) {
    ArrayList<Cliente> clients = new ArrayList<>();
    if (name == null) {
      return clients;
    }

    for (Cliente client : this.service.clients) {
      if (client.getFullName().toLowerCase().contains(name.toLowerCase())) {
        clients.add(client);
      }
    }
    return clients;
  }

  public Optional<Cliente> findClientByDni(String dni) {
    if (dni == null || dni.trim().isEmpty()) return Optional.empty();
    String normalizedDni = dni.trim();
    for (Cliente client : this.service.clients) {
      if (client.getDni() != null && client.getDni().trim().equalsIgnoreCase(normalizedDni)) {
        return Optional.of(client);
      }
    }
    return Optional.empty();
  }

  public void updateClient(Cliente client) {
    Optional<Cliente> o = this.findClient(client.getFullName());

    if (o.isPresent()) {
      int index = this.service.clients.indexOf(o.get());
      this.service.clients.set(index, client);
    }
  }

  public void deleteClient(Cliente client) {
    this.service.clients.remove(client);
  }
}
