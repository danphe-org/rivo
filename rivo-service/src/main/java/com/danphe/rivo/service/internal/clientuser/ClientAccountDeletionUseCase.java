package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.repository.api.ClientUserRepository;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;

final class ClientAccountDeletionUseCase implements UseCase<ClientAccountDeletionUseCase.Request, Boolean> {
  record Request(String userId, String email, String currentPassword) {}

  private final ClientUserRepository users;
  private final PasswordEncoder encoder;
  private final String unavailableAccountHash;

  ClientAccountDeletionUseCase(ClientUserRepository users, PasswordEncoder encoder) {
    this.users = users;
    this.encoder = encoder;
    unavailableAccountHash = encoder.encode(java.util.UUID.randomUUID().toString());
  }

  @Override
  public Boolean execute(Request request) {
    var account = validate(request);
    if (account.isEmpty()) return false;
    var user = account.get();
    if (!users.purgeAccount(user.getId(), user.getEmail())) {
      throw new IllegalStateException("Locked account could not be removed");
    }
    return true;
  }

  private Optional<UserDomain> validate(Request request) {
    var account = request.userId() == null
        ? users.lockAccountForDeletionByEmail(request.email().trim())
        : users.lockPasswordAccountById(request.userId());
    String hash = account.map(UserDomain::getPassword).orElse(unavailableAccountHash);
    boolean passwordMatches;
    try {
      passwordMatches = encoder.matches(request.currentPassword(), hash);
    } catch (IllegalArgumentException invalidPassword) {
      return Optional.empty();
    }
    return passwordMatches ? account.filter(user -> user.getPassword() != null) : Optional.empty();
  }
}
