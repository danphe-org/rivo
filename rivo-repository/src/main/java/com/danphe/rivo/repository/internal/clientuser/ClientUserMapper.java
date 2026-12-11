package com.danphe.rivo.repository.internal.clientuser;

import com.danphe.rivo.common.user.UserFilter;
import com.danphe.rivo.repository.internal.userrole.UserRoleEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ClientUserMapper {

  int insert(ClientUserEntity entity);

  int update(ClientUserEntity entity);

  ClientUserEntity lockPasswordAccountByEmail(@Param("email") String email);

  ClientUserEntity lockPasswordAccountById(@Param("id") String id);

  void replacePassword(@Param("id") String id, @Param("passwordHash") String passwordHash);

  ClientUserEntity lockAccountForDeletionByEmail(@Param("email") String email);

  void cancelMatchesWithDeletedOpponent(@Param("id") String id);

  void deleteAccountNotifications(@Param("id") String id);

  void deleteAccountAudits(@Param("id") String id);

  void deleteAccountCodes(@Param("email") String email);

  int deleteAccount(@Param("id") String id);

  int delete(ClientUserEntity entity);

  Boolean findWhatsAppSharingEnabled(@Param("id") String id);

  int updateWhatsAppSharing(
      @Param("id") String id, @Param("enabled") boolean enabled, @Param("phone") String phone);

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
