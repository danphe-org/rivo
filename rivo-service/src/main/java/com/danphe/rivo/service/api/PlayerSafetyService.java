package com.danphe.rivo.service.api;

import java.util.List;

public interface PlayerSafetyService {
  enum Reason { HARASSMENT, SPAM_OR_SCAM, INAPPROPRIATE_CONTENT, OTHER }

  record Target(String matchRequestId, String responseId) {}

  record BlockedPlayer(String id, String displayName) {}

  void report(String actorId, Target target, Reason reason, String details);

  void block(String actorId, Target target);

  List<BlockedPlayer> getBlocks(String actorId);

  void unblock(String actorId, String blockedId);
}
