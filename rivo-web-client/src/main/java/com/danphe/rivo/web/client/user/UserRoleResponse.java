package com.danphe.rivo.web.client.user;

import com.danphe.rivo.common.user.UserRoleDomain;
import java.time.LocalDateTime;

public record UserRoleResponse(
    String id,
    String userId,
    String role,
    LocalDateTime createdOn,
    LocalDateTime modifiedOn,
    boolean active,
    boolean deleted
) {
  public static UserRoleResponse from(UserRoleDomain domain) {
    if (domain == null) return null;
    return new UserRoleResponse(
        domain.getId(),
        domain.getUserId(),
        domain.getRole(),
        domain.getCreatedOn(),
        domain.getLastModifiedOn(),
        domain.isActive(),
        domain.isDeleted()
    );
  }
}
