package com.danphe.rivo.common.user;

public enum UserRole {
  CLIENT;

  public boolean isClient() {
    return this == CLIENT;
  }

  public static UserRole fromString(String role) {
    return CLIENT;
  }
}
