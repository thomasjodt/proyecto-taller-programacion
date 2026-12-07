package com.hotel.model;

public class Integrante {
  private String name;
  private String code;
  private String career;

  public Integrante() {}
  public Integrante(String name, String code, String career) {
    this.name = name;
    this.code = code;
    this.career = career;
  }

  public String getName() {
    return name;
  }

  public String getCode() {
    return code;
  }

  public String getCareer() {
    return career;
  }
}
