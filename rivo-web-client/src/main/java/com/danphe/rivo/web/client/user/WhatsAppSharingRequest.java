package com.danphe.rivo.web.client.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record WhatsAppSharingRequest(
    @NotNull Boolean enabled,
    @Pattern(regexp = "\\+?[0-9]{7,20}") String phone
) {
  @AssertTrue(message = "Confirm your profile phone number before turning on sharing")
  @JsonIgnore
  public boolean isPhoneConfirmed() {
    return !Boolean.TRUE.equals(enabled) || phone != null;
  }
}
