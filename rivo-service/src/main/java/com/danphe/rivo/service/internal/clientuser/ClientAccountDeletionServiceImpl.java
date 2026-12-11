package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.repository.api.ClientUserRepository;
import com.danphe.rivo.service.api.ClientAccountDeletionService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientAccountDeletionServiceImpl implements ClientAccountDeletionService {
  private final ClientAccountDeletionUseCase deletion;

  public ClientAccountDeletionServiceImpl(ClientUserRepository users, PasswordEncoder encoder) {
    deletion = new ClientAccountDeletionUseCase(users, encoder);
  }

  @Override
  @Transactional
  public void deleteSignedInAccount(String userId, String currentPassword) {
    if (!deletion.execute(new ClientAccountDeletionUseCase.Request(userId, null, currentPassword))) {
      throw new AppException("Current password is incorrect");
    }
  }

  @Override
  @Transactional
  public boolean deleteAccountByEmail(String email, String currentPassword) {
    return deletion.execute(new ClientAccountDeletionUseCase.Request(null, email, currentPassword));
  }
}
