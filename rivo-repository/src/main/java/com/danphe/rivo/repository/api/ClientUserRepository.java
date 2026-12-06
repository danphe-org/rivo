package com.danphe.rivo.repository.api;

import java.util.Optional;

public interface ClientUserRepository extends UserRepository {

  Optional<Boolean> findWhatsAppSharingEnabled(String userId);

  int updateWhatsAppSharing(String userId, boolean enabled, String phone);
}
