package com.danphe.rivo.repository.api;

import com.danphe.rivo.common.user.UserDomain;
import java.util.Optional;

public interface ClientUserRepository extends UserRepository {
  Optional<UserDomain> findByGoogleSubject(String subject);

  void bindGoogleSubject(String userId, String subject);

  Optional<UserDomain> lockPasswordAccountByEmail(String email);

  Optional<UserDomain> lockPasswordAccountById(String id);

  void replacePassword(String id, String passwordHash);

  Optional<UserDomain> lockAccountByEmail(String email);

  boolean markRegistrationVerified(String id);

  boolean purgeAccount(String id, String email);

}
