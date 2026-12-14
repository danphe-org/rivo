package com.danphe.rivo.service.internal.otp.usecase;

import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.otp.OtpDomain;
import com.danphe.rivo.common.otp.OtpVerificationRejectedException;
import com.danphe.rivo.repository.api.ClientOtpRepository;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;

public class OtpVerifyUseCase implements UseCase<OtpVerifyCommand, Boolean> {

  private final ClientOtpRepository repository;
  private final PasswordEncoder passwordEncoder;

  public OtpVerifyUseCase(ClientOtpRepository repository, PasswordEncoder passwordEncoder) {
    this.repository = repository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public Boolean execute(OtpVerifyCommand request) {
    return process(request, validate(request));
  }

  private OtpDomain validate(OtpVerifyCommand request) {
    String normalizedIdentifier = request.identifier().trim().toLowerCase(Locale.ROOT);
    OtpDomain otp = repository.lockLatestActiveByIdentifierAndPurpose(
        normalizedIdentifier, request.purpose().name())
        .orElseThrow(() -> new OtpVerificationRejectedException("No active OTP request found. Please request a new OTP."));

    if (otp.getExpiresAt() != null && otp.getExpiresAt().isBefore(LocalDateTime.now())) {
      throw new OtpVerificationRejectedException("OTP has expired. Please request a new OTP.");
    }

    if (otp.getAttempts() >= otp.getMaxAttempts()) {
      throw new OtpVerificationRejectedException("Maximum verification attempts exceeded. Please request a new OTP.");
    }
    return otp;
  }

  private boolean process(OtpVerifyCommand request, OtpDomain otp) {
    if (!passwordEncoder.matches(request.plainOtp().trim(), otp.getOtpHash())) {
      int updatedAttempts = otp.getAttempts() + 1;
      otp.setAttempts(updatedAttempts);
      otp.setLastModifiedOn(LocalDateTime.now());
      otp.setLastModifiedBy("SYSTEM");
      if (updatedAttempts >= otp.getMaxAttempts()) {
        otp.setActive(false);
      }
      updateOtp(otp);

      int remaining = otp.getMaxAttempts() - updatedAttempts;
      if (remaining <= 0) {
        throw new OtpVerificationRejectedException("Maximum verification attempts exceeded. Please request a new OTP.");
      }
      throw new OtpVerificationRejectedException("Invalid OTP. " + remaining + " attempt(s) remaining.");
    }

    otp.setConsumed(true);
    otp.setConsumedAt(LocalDateTime.now());
    otp.setLastModifiedOn(LocalDateTime.now());
    otp.setLastModifiedBy("SYSTEM");
    updateOtp(otp);

    return true;
  }

  private void updateOtp(OtpDomain otp) {
    if (repository.update(otp) != 1) {
      throw new IllegalStateException("Could not update the locked OTP");
    }
  }
}
