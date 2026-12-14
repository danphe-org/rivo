package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.otp.OtpPurpose;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.repository.api.ClientUserRepository;
import com.danphe.rivo.service.api.OtpService;

final class ClientRegistrationOtpUseCase implements UseCase<ClientRegistrationOtpUseCase.Request, UserDomain> {

  record Request(String email, String code) {}

  private final ClientUserRepository users;
  private final OtpService otp;

  ClientRegistrationOtpUseCase(ClientUserRepository users, OtpService otp) {
    this.users = users;
    this.otp = otp;
  }

  @Override
  public UserDomain execute(Request request) {
    UserDomain user = validate(request.email());
    if (!otp.verifyOtp(user.getEmail(), request.code(), OtpPurpose.REGISTRATION)) {
      throw new IllegalStateException("OTP verification did not complete");
    }
    if (!users.markRegistrationVerified(user.getId())) {
      throw new IllegalStateException("Could not verify the locked account");
    }
    return users.findById(user.getId()).orElseThrow();
  }

  void resend(String email) {
    UserDomain user = validate(email);
    otp.resendOtp(user.getEmail(), OtpPurpose.REGISTRATION);
  }

  private UserDomain validate(String email) {
    UserDomain user = users.lockAccountByEmail(email.trim())
        .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
    if (user.isVerified()) {
      throw new AppException("Account is already verified");
    }
    if (!user.isActive()) {
      throw new AppException("User account is inactive");
    }
    return user;
  }
}
