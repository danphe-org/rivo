package com.danphe.rivo.service.api;

public interface ClientAccountDeletionService {
  void deleteSignedInAccount(String userId, String currentPassword);

  boolean deleteAccountByEmail(String email, String currentPassword);
}
