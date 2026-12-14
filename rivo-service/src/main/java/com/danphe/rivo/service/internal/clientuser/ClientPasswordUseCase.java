package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.otp.OtpPurpose;
import com.danphe.rivo.common.otp.OtpVerificationRejectedException;
import com.danphe.rivo.common.library.base.service.api.UseCase;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.repository.api.ClientOtpRepository;
import com.danphe.rivo.repository.api.ClientUserRepository;
import com.danphe.rivo.service.api.OtpService;
import com.danphe.rivo.service.internal.user.PasswordValidator;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;

final class ClientPasswordUseCase implements UseCase<ClientPasswordUseCase.Command, Boolean> {
  sealed interface Command permits RequestReset, Reset, Change {}

  record RequestReset(String email) implements Command {}

  record Reset(String email, String code, String newPassword) implements Command {}

  record Change(String userId, String currentPassword, String newPassword) implements Command {}

  private static final OtpPurpose RESET = OtpPurpose.PASSWORD_RESET;

  private final ClientUserRepository users;
  private final ClientOtpRepository codes;
  private final OtpService otp;
  private final PasswordEncoder encoder;

  ClientPasswordUseCase(
      ClientUserRepository users, ClientOtpRepository codes, OtpService otp, PasswordEncoder encoder) {
    this.users = users;
    this.codes = codes;
    this.otp = otp;
    this.encoder = encoder;
  }

  @Override
  public Boolean execute(Command command) {
    return switch (command) {
      case RequestReset request -> {
        requestReset(request.email());
        yield true;
      }
      case Reset request -> reset(request.email(), request.code(), request.newPassword());
      case Change request -> {
        change(request.userId(), request.currentPassword(), request.newPassword());
        yield true;
      }
    };
  }

  private void requestReset(String email) {
    users.lockPasswordAccountByEmail(email.trim())
        .ifPresent(user -> otp.sendOtp(user.getEmail(), RESET));
  }

  private boolean reset(String email, String code, String newPassword) {
    validateNewPassword(newPassword);
    var account = users.lockPasswordAccountByEmail(email.trim());
    if (account.isEmpty()) return false;
    var user = account.get();
    try {
      if (!otp.verifyOtp(user.getEmail(), code, RESET)) return false;
    } catch (OtpVerificationRejectedException invalidCode) {
      return false;
    }
    replacePassword(user, newPassword);
    return true;
  }

  private void change(String userId, String currentPassword, String newPassword) {
    validateNewPassword(newPassword);
    var user = users.lockPasswordAccountById(userId)
        .orElseThrow(() -> new AppException("Password change is unavailable for this account"));
    if (user.getPassword() == null || !encoder.matches(currentPassword, user.getPassword())) {
      throw new AppException("Current password is incorrect");
    }
    if (currentPassword.equals(newPassword)) {
      throw new AppException("Choose a password different from your current password");
    }
    replacePassword(user, newPassword);
  }

  private void validateNewPassword(String password) {
    PasswordValidator.validate(password);
    if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
      throw new AppException("Use a shorter password");
    }
  }

  private void replacePassword(UserDomain user, String password) {
    users.replacePassword(user.getId(), encoder.encode(password));
    codes.invalidateExistingByIdentifierAndPurpose(
        user.getEmail().trim().toLowerCase(java.util.Locale.ROOT), RESET.name());
  }
}
