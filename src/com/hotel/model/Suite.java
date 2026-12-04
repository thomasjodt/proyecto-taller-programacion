package com.hotel.model;

public class Suite extends Habitacion {
  public Suite() {
    this.setPrice(75);
  }
  public Suite(int floor, int number, boolean isAvailable) {
    super(floor, number, isAvailable);
    this.setPrice(75);
  }
}
