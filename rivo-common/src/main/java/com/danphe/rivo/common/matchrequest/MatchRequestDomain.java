package com.danphe.rivo.common.matchrequest;

import com.danphe.rivo.common.library.base.service.api.AbstractDomain;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MatchRequestDomain extends AbstractDomain {

  private String requestedBy;
  private String requestType;
  private String status;
  private String game;
  private String category;
  private String message;
  private LocalDateTime time;
  private Integer durationMinutes;
  private CostSharingRule costSharingRule;
  private boolean costSharingLocked;
  private String location;
  private Integer playersNeeded;
  private boolean urgent;

  private String requestedByName;
  private String requestedByEmail;

  public MatchRequestType getMatchRequestType() {
    return MatchRequestType.fromString(this.requestType);
  }

  public MatchRequestStatus getMatchRequestStatus() {
    return MatchRequestStatus.fromString(this.status);
  }

  public com.danphe.rivo.common.category.Category getCategoryEnum() {
    return com.danphe.rivo.common.category.Category.fromString(this.category);
  }
}
