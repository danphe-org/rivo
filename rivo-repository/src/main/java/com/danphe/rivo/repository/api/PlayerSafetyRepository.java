package com.danphe.rivo.repository.api;

import java.util.List;

public interface PlayerSafetyRepository {

  record BlockedPlayer(String id, String displayName) {}

  record Report(String id, String reporterId, String reportedId, String matchRequestId,
                String reason, String details, boolean reportPost) {}

  void lockPair(String firstId, String secondId);

  boolean hasBlockBetween(String firstId, String secondId);

  List<BlockedPlayer> findBlocks(String blockerId);

  void block(String blockerId, String blockedId);

  void unblock(String blockerId, String blockedId);

  boolean insertReport(Report report);
}
