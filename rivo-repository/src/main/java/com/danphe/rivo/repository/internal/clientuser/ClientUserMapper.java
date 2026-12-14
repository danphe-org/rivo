package com.danphe.rivo.repository.internal.clientuser;

import com.danphe.rivo.common.user.UserFilter;
import com.danphe.rivo.repository.internal.userrole.UserRoleEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ClientUserMapper {
  String findUserIdByGoogleSubject(@Param("subject") String subject);

  void bindGoogleSubject(@Param("id") String id, @Param("subject") String subject);

  int insert(ClientUserEntity entity);

  int update(ClientUserEntity entity);

  ClientUserEntity lockPasswordAccountByEmail(@Param("email") String email);

  ClientUserEntity lockPasswordAccountById(@Param("id") String id);

  void replacePassword(@Param("id") String id, @Param("passwordHash") String passwordHash);

  ClientUserEntity lockAccountByEmail(@Param("email") String email);

  int markRegistrationVerified(@Param("id") String id);

  void cancelMatchesWithDeletedOpponent(@Param("id") String id);

  void deleteAccountNotifications(@Param("id") String id);

  void deleteAccountAudits(@Param("id") String id);

  void deleteAccountCodes(@Param("email") String email);

  int deleteAccount(@Param("id") String id);

  int delete(ClientUserEntity entity);

  ClientUserEntity findById(@Param("id") String id);

  ClientUserEntity findByEmail(@Param("email") String email);

  ClientUserEntity findByPhone(@Param("phone") String phone);

  List<ClientUserEntity> findAll(@Param("filter") UserFilter filter);

  List<ClientUserEntity> findAllWithoutPagination(@Param("filter") UserFilter filter);

  int countAll(@Param("filter") UserFilter filter);

  int insertRole(UserRoleEntity role);

  int deleteRolesByUserId(@Param("userId") String userId);

  List<UserRoleEntity> findRolesByUserId(@Param("userId") String userId);

  List<UserRoleEntity> findAllRolesByUserIds(@Param("userIds") List<String> userIds);
}
