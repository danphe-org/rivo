package com.danphe.rivo.service.internal.clientuser;

import com.danphe.rivo.common.library.base.common.Page;
import com.danphe.rivo.common.otp.OtpPurpose;
import com.danphe.rivo.common.otp.OtpVerificationRejectedException;
import com.danphe.rivo.common.user.UserDomain;
import com.danphe.rivo.common.user.UserFilter;
import com.danphe.rivo.common.user.UserRole;
import com.danphe.rivo.repository.api.AuditDao;
import com.danphe.rivo.repository.api.ClientUserRepository;
import com.danphe.rivo.repository.internal.clientuser.ClientUserEntityConverter;
import com.danphe.rivo.service.api.ClientUserService;
import com.danphe.rivo.service.api.OtpService;
import com.danphe.rivo.service.internal.user.usecase.UserAddUseCase;
import com.danphe.rivo.service.internal.user.usecase.UserDeleteUseCase;
import com.danphe.rivo.service.internal.user.usecase.UserGetUseCase;
import com.danphe.rivo.service.internal.user.usecase.UserSearchUseCase;
import com.danphe.rivo.service.internal.user.usecase.UserUpdateUseCase;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("clientUserService")
public class ClientUserServiceImpl implements ClientUserService {

  private final ClientUserRepository repository;
  private final ClientUserEntityConverter converter;
  private final AuditDao auditDao;
  private final PasswordEncoder passwordEncoder;
  private final OtpService otpService;

  public ClientUserServiceImpl(
      @Qualifier("clientUserRepository") ClientUserRepository repository,
      ClientUserEntityConverter converter,
      AuditDao auditDao,
      PasswordEncoder passwordEncoder,
      OtpService otpService) {
    this.repository = repository;
    this.converter = converter;
    this.auditDao = auditDao;
    this.passwordEncoder = passwordEncoder;
    this.otpService = otpService;
  }

  @Override
  @Transactional
  public UserDomain insert(UserDomain domain) {
    return insert(domain, null);
  }

  @Override
  @Transactional
  public UserDomain insert(UserDomain domain, UserDomain actor) {
    UserAddUseCase useCase = new UserAddUseCase(this.converter, this.auditDao, this.repository, this.passwordEncoder, actor);
    return useCase.execute(domain);
  }

  @Override
  @Transactional
  public UserDomain signInWithGoogle(String subject, String email, String name) {
    UserAddUseCase registration = new UserAddUseCase(converter, auditDao, repository, passwordEncoder);
    return new GoogleSignInUseCase(repository, registration)
        .execute(new GoogleSignInUseCase.Request(subject, email, name));
  }

  @Override
  @Transactional
  public UserDomain register(UserDomain domain) {
    domain.setRole(UserRole.CLIENT.name());
    domain.setCreatedBy("SELF_REGISTRATION");
    domain.setLastModifiedBy("SELF_REGISTRATION");
    domain.setRemark("User self-registration");
    domain.setVerified(false);
    UserAddUseCase useCase = new UserAddUseCase(this.converter, this.auditDao, this.repository, this.passwordEncoder);
    return useCase.execute(domain);
  }

  @Override
  @Transactional
  public UserDomain registerWithVerification(UserDomain domain) {
    UserDomain created = register(domain);
    otpService.sendOtp(created.getEmail(), OtpPurpose.REGISTRATION);
    return created;
  }

  @Override
  @Transactional(noRollbackFor = OtpVerificationRejectedException.class)
  public UserDomain verifyRegistration(String email, String code) {
    return new ClientRegistrationOtpUseCase(repository, otpService)
        .execute(new ClientRegistrationOtpUseCase.Request(email, code));
  }

  @Override
  @Transactional
  public void resendRegistrationOtp(String email) {
    new ClientRegistrationOtpUseCase(repository, otpService).resend(email);
  }

  @Override
  @Transactional
  public UserDomain update(UserDomain domain, UserDomain actor) {
    UserUpdateUseCase useCase = new UserUpdateUseCase(
        this.converter, this.auditDao, this.repository, actor);
    return useCase.execute(domain);
  }

  @Override
  @Transactional
  public void delete(String id, UserDomain actor) {
    UserDomain domain = new UserDomain();
    domain.setId(id);
    UserDeleteUseCase useCase = new UserDeleteUseCase(this.converter, this.auditDao, this.repository, actor);
    useCase.execute(domain);
  }

  @Override
  public Optional<UserDomain> findById(String id) {
    return repository.findById(id);
  }

  @Override
  public UserDomain getById(String id, UserDomain actor) {
    UserGetUseCase useCase = new UserGetUseCase(this.repository, actor);
    return useCase.execute(id);
  }

  @Override
  public Optional<UserDomain> findByEmail(String email) {
    return repository.findByEmail(email);
  }

  @Override
  public Optional<UserDomain> findByPhone(String phone) {
    return repository.findByPhone(phone);
  }

  @Override
  public Optional<UserDomain> findOne(UserFilter filter) {
    return repository.findOne(filter);
  }

  @Override
  public List<UserDomain> findAllWithoutPagination(UserFilter filter) {
    return repository.findAll(filter);
  }

  @Override
  public Page<UserDomain> findAll(UserFilter filter) {
    return findAll(filter, null);
  }

  @Override
  public Page<UserDomain> findAll(UserFilter filter, UserDomain actor) {
    UserSearchUseCase useCase = new UserSearchUseCase(this.repository, actor);
    return useCase.execute(filter);
  }
}
