package com.danphe.rivo.service.api;

public interface ClientPasswordService {
  void requestReset(String email);

  boolean reset(String email, String code, String newPassword);

  void change(String userId, String currentPassword, String newPassword);
}
