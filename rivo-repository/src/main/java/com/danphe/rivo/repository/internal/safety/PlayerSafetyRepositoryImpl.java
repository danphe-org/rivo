package com.danphe.rivo.repository.internal.safety;

import com.danphe.rivo.repository.api.PlayerSafetyRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class PlayerSafetyRepositoryImpl implements PlayerSafetyRepository {
  private final PlayerSafetyMapper mapper;

  public PlayerSafetyRepositoryImpl(PlayerSafetyMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public void lockPair(String firstId, String secondId) {
    mapper.lockPair(firstId, secondId);
  }

  @Override
  public boolean hasBlockBetween(String firstId, String secondId) {
    return mapper.hasBlockBetween(firstId, secondId);
  }

  @Override
  public List<BlockedPlayer> findBlocks(String blockerId) {
    return mapper.findBlocks(blockerId);
  }

  @Override
  public void block(String blockerId, String blockedId) {
    mapper.block(blockerId, blockedId);
  }

  @Override
  public void unblock(String blockerId, String blockedId) {
    mapper.unblock(blockerId, blockedId);
  }

  @Override
  public boolean insertReport(Report report) {
    return mapper.insertReport(report) == 1;
  }
}
