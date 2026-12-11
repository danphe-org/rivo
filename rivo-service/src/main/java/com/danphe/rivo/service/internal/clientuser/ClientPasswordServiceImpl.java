package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.repository.api.ClientOtpRepository;
import com.danphe.rivo.repository.api.ClientUserRepository;
import com.danphe.rivo.service.api.ClientPasswordService;
import com.danphe.rivo.service.api.OtpService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientPasswordServiceImpl implements ClientPasswordService {

  private final ClientPasswordUseCase passwords;

  public ClientPasswordServiceImpl(
      ClientUserRepository users, ClientOtpRepository codes, OtpService otp, PasswordEncoder encoder) {
    this.passwords = new ClientPasswordUseCase(users, codes, otp, encoder);
  }

  @Override
  @Transactional
  public void requestReset(String email) {
    passwords.execute(new ClientPasswordUseCase.RequestReset(email));
  }

  @Override
  @Transactional
  public boolean reset(String email, String code, String newPassword) {
    return passwords.execute(new ClientPasswordUseCase.Reset(email, code, newPassword));
  }

  @Override
  @Transactional
  public void change(String userId, String currentPassword, String newPassword) {
    passwords.execute(new ClientPasswordUseCase.Change(userId, currentPassword, newPassword));
  }
}
