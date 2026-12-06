package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.repository.api.ClientUserRepository;

final class WhatsAppSharingUpdateUseCase
    implements UseCase<WhatsAppSharingUpdateUseCase.Request, Boolean> {

  record Request(String userId, boolean enabled, String phone) {}

  private final ClientUserRepository repository;

  WhatsAppSharingUpdateUseCase(ClientUserRepository repository) {
    this.repository = repository;
  }

  @Override
  public Boolean execute(Request request) {
    validate(request);
    if (repository.updateWhatsAppSharing(request.userId(), request.enabled(), request.phone()) == 0) {
      throw new AppException("Your profile changed. Refresh it and try again.");
    }
    return request.enabled();
  }

  private void validate(Request request) {
    var user = repository.findById(request.userId())
        .filter(profile -> profile.isActive() && !profile.isDeleted())
        .orElseThrow(() -> new NotFoundException("Profile is unavailable"));
    if (request.enabled() && !request.phone().equals(user.getPhone())) {
      throw new AppException("Select your current profile phone number before turning on sharing.");
    }
  }
}
