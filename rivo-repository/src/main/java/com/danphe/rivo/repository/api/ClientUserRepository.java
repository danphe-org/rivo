package com.danphe.rivo.repository.api;

import com.danphe.rivo.common.user.UserDomain;
import java.util.Optional;

public interface ClientUserRepository extends UserRepository {

  Optional<UserDomain> lockPasswordAccountByEmail(String email);

  Optional<UserDomain> lockPasswordAccountById(String id);

  void replacePassword(String id, String passwordHash);

  Optional<UserDomain> lockAccountForDeletionByEmail(String email);

  boolean purgeAccount(String id, String email);

  Optional<Boolean> findWhatsAppSharingEnabled(String userId);

  int updateWhatsAppSharing(String userId, boolean enabled, String phone);
}
