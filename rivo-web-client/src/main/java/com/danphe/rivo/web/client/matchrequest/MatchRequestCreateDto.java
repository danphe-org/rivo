package com.danphe.rivo.web.client.matchrequest;

import com.danphe.rivo.common.matchrequest.CostSharingRule;
import com.danphe.rivo.common.matchrequest.MatchRequestDomain;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record MatchRequestCreateDto(
    @NotBlank(message = "Game is required")
    @Size(max = 100, message = "Game name cannot exceed 100 characters")
    String game,

    @NotNull(message = "Request type is required")
    @NotBlank(message = "Request type cannot be blank")
    @Pattern(regexp = "(?i)^(OPPONENT|TEAMMATE)$", message = "Request type must be either OPPONENT or TEAMMATE")
    String requestType,

    @Size(max = 100, message = "Category cannot exceed 100 characters")
    String category,

    @Size(max = 2000, message = "Message cannot exceed 2000 characters")
    String message,

    LocalDateTime time,

    @Min(value = 1, message = "Duration must be at least 1 minutes")
    @Max(value = 1440, message = "Duration cannot exceed 24 hours")
    Integer durationMinutes,

    @Pattern(regexp = "SPLIT_EVENLY|LOSING_SIDE_PAYS|FREE", message = "Choose a valid cost sharing rule")
    String costSharingRule,

    @Size(max = 255, message = "Location cannot exceed 255 characters")
    String location,

    @Min(value = 1, message = "Players needed must be at least 1")
    @Max(value = 100, message = "Players needed cannot exceed 100")
    @JsonAlias({"playersCount", "numberOfPlayers"})
    Integer playersNeeded,

    Boolean urgent
) {
  public MatchRequestDomain toDomain() {
    MatchRequestDomain domain = new MatchRequestDomain();
    domain.setGame(game);
    domain.setRequestType(requestType);
    domain.setCategory(category);
    domain.setMessage(message);
    domain.setTime(time);
    domain.setDurationMinutes(durationMinutes);
    domain.setCostSharingRule(costSharingRule == null ? null : CostSharingRule.valueOf(costSharingRule));
    domain.setLocation(location);
    domain.setPlayersNeeded(playersNeeded);
    domain.setUrgent(Boolean.TRUE.equals(urgent));
    return domain;
  }
}
