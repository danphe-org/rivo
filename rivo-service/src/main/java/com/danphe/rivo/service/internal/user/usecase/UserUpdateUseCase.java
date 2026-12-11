package com.danphe.rivo.service.internal.user.usecase;

import com.danphe.rivo.common.abstracts.AbstractUpdateUseCase;
import com.danphe.rivo.common.library.base.dao.api.AbstractDao;
import com.danphe.rivo.common.library.base.dao.entity.EntityConverter;
import com.danphe.rivo.common.library.base.exception.AppException;
import com.danphe.rivo.common.library.base.exception.ForbiddenException;
import com.danphe.rivo.common.library.base.exception.NotFoundException;
import com.danphe.rivo.common.modules.SystemModules;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.repository.api.ClientUserRepository;
import java.util.Optional;
import java.util.regex.Pattern;

public class UserUpdateUseCase extends AbstractUpdateUseCase<UserDomain, UserDomain> {

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final Pattern PHONE_PATTERN =
      Pattern.compile("^[+]?[0-9]{7,20}$");

  private final ClientUserRepository userRepository;
  private final UserDomain actor;

  public UserUpdateUseCase(
      EntityConverter converter,
      AbstractDao auditDao,
      ClientUserRepository userRepository,
      UserDomain actor) {
    super(converter, auditDao, userRepository);
    this.userRepository = userRepository;
    this.actor = actor;
  }

  @Override
  protected void validate(UserDomain req) {
    if (req.getId() == null || req.getId().isBlank()) {
      throw new AppException("User id is required for update");
    }

    UserDomain oldUser = userRepository.findById(req.getId())
        .orElseThrow(() -> new NotFoundException("User not found with id: " + req.getId()));

    if (req.getPassword() != null) {
      throw new AppException("Use Change password to update your password");
    }
    if (req.getEmail() != null && !oldUser.getEmail().equalsIgnoreCase(req.getEmail().trim())) {
      throw new AppException("The account email cannot be changed here");
    }

    if (actor != null && !req.getId().equalsIgnoreCase(actor.getId())) {
      throw new ForbiddenException("Access denied: You can only update your own data");
    }
    if (actor != null && req.isActive() != oldUser.isActive()) {
      throw new ForbiddenException("Clients cannot change account status");
    }

    if (req.getName() != null) {
      String trimmedName = req.getName().trim();
      if (trimmedName.length() < 2 || trimmedName.length() > 100) {
        throw new AppException("Name must be between 2 and 100 characters");
      }
    }

    if (req.getEmail() != null) {
      String trimmedEmail = req.getEmail().trim().toLowerCase();
      if (!EMAIL_PATTERN.matcher(trimmedEmail).matches() || trimmedEmail.length() > 255) {
        throw new AppException("Invalid email format");
      }
      Optional<UserDomain> existing = userRepository.findByEmail(trimmedEmail);
      if (existing.isPresent() && !existing.get().getId().equalsIgnoreCase(req.getId())) {
        throw new AppException("User with email '" + trimmedEmail + "' already exists");
      }
    }

    if (req.getPhone() != null && !req.getPhone().trim().isBlank()) {
      String trimmedPhone = req.getPhone().trim();
      if (!PHONE_PATTERN.matcher(trimmedPhone).matches()) {
        throw new AppException("Phone number must contain between 7 and 20 digits");
      }
      Optional<UserDomain> existing = userRepository.findByPhone(trimmedPhone);
      if (existing.isPresent() && !existing.get().getId().equalsIgnoreCase(req.getId())) {
        throw new AppException("User with phone '" + trimmedPhone + "' already exists");
      }
    }
  }

  @Override
  protected void preProcessing(UserDomain domain, UserDomain oldDomain) {
    if (domain.getName() != null) {
      domain.setName(domain.getName().trim());
    } else {
      domain.setName(oldDomain.getName());
    }

    if (domain.getEmail() != null) {
      domain.setEmail(domain.getEmail().trim().toLowerCase());
    } else {
      domain.setEmail(oldDomain.getEmail());
    }

    if (domain.getPhone() != null) {
      domain.setPhone(domain.getPhone().trim());
    } else {
      domain.setPhone(oldDomain.getPhone());
    }

    domain.setRoles(oldDomain.getRoles());
    domain.setVerified(oldDomain.getVerified());
  }

  @Override
  protected int update(UserDomain domain) {
    int count = this.userRepository.update(domain);
    if (count == 0) {
      throw new NotFoundException("Profile is unavailable");
    }
    return count;
  }

  @Override
  protected String getEntity() {
    return SystemModules.USER.getEntity();
  }

  @Override
  protected UserDomain prepareResponse(UserDomain domain) {
    return userRepository.findById(domain.getId()).orElse(domain);
  }
}
