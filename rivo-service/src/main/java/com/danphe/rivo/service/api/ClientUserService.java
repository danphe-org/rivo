package com.danphe.rivo.service.api;

import com.danphe.rivo.common.user.UserDomain;

public interface ClientUserService extends UserService {
  UserDomain signInWithGoogle(String subject, String email, String name);

  UserDomain registerWithVerification(UserDomain domain);

  void markVerified(String userId);
}
