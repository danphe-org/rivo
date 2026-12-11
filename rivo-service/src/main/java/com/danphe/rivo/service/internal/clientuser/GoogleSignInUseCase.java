package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.UnauthorizedException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.repository.api.ClientUserRepository;
import com.danphe.rivo.service.internal.user.usecase.UserAddUseCase;
import java.util.Optional;

final class GoogleSignInUseCase implements UseCase<GoogleSignInUseCase.Request, UserDomain> {

  record Request(String subject, String email, String name) {}

  private final ClientUserRepository users;
  private final UserAddUseCase registration;

  GoogleSignInUseCase(ClientUserRepository users, UserAddUseCase registration) {
    this.users = users;
    this.registration = registration;
  }

  @Override
  public UserDomain execute(Request request) {
    return validate(request).orElseGet(() -> {
      UserDomain user = new UserDomain();
      user.setName(request.name());
      user.setEmail(request.email());
      user.setVerified(true);
      user.setRemark("Google sign-in registration");
      UserDomain created = registration.execute(user);
      users.bindGoogleSubject(created.getId(), request.subject());
      return created;
    });
  }

  private Optional<UserDomain> validate(Request request) {
    Optional<UserDomain> linked = users.findByGoogleSubject(request.subject());
    if (linked.isPresent()) {
      UserDomain user = linked.get();
      if (!user.isActive() || user.isDeleted() || !user.isVerified()) {
        throw new UnauthorizedException("Account unavailable");
      }
      return linked;
    }
    if (users.findByEmail(request.email()).isPresent()) {
      throw new AppException("409", "Use the existing sign-in method for this account");
    }
    return Optional.empty();
  }
}
