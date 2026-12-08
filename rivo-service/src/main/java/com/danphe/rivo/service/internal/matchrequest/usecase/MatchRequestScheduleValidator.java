package com.danphe.rivo.service.internal.matchrequest.usecase;

import com.danphe.rivo.common.library.base.exception.AppException;
import java.time.LocalDateTime;

final class MatchRequestScheduleValidator {

  private MatchRequestScheduleValidator() {}

  static void validateDuration(Integer durationMinutes, LocalDateTime time) {
    if (durationMinutes != null && durationMinutes > 0 && time == null) {
      throw new AppException("Choose a start date and time before setting the duration");
    }
  }

  static void validateChallengeTime(LocalDateTime time) {
    if (time == null || time.isBefore(LocalDateTime.now().plusHours(6))) {
      throw new AppException("Opponent challenges must be scheduled at least 6 hours in advance");
    }
  }
}
