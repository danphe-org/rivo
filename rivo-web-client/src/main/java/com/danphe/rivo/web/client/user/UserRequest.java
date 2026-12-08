package com.danphe.rivo.web.client.user;

import com.danphe.rivo.common.user.UserDomain;
import jakarta.validation.constraints.Pattern;

public record UserRequest(
    String name,
    String email,
    String password,
    String phone,
    @Pattern(
        regexp = "initials|football|basketball|badminton|running|volleyball|cricket|tennis|cycling|gaming",
        message = "Choose an available profile avatar")
    String avatarId
) {
  public UserDomain toDomain() {
    UserDomain domain = new UserDomain();
    domain.setName(name);
    domain.setEmail(email);
    domain.setPassword(password);
    domain.setPhone(phone);
    return domain;
  }
}
