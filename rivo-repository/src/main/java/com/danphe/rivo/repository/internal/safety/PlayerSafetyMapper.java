package com.danphe.rivo.repository.internal.safety;

import com.danphe.rivo.repository.api.PlayerSafetyRepository.BlockedPlayer;
import com.danphe.rivo.repository.api.PlayerSafetyRepository.Report;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PlayerSafetyMapper {
  boolean lockPair(@Param("firstId") String firstId, @Param("secondId") String secondId);
  boolean hasBlockBetween(@Param("firstId") String firstId, @Param("secondId") String secondId);
  List<BlockedPlayer> findBlocks(@Param("blockerId") String blockerId);
  void block(@Param("blockerId") String blockerId, @Param("blockedId") String blockedId);
  void unblock(@Param("blockerId") String blockerId, @Param("blockedId") String blockedId);
  int insertReport(Report report);
}
