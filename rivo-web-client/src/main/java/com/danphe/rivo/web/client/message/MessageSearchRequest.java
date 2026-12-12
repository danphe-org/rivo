package com.danphe.rivo.web.client.message;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public record MessageSearchRequest(
    @Min(1) @Max(50) int limit,
    @Valid Cursor before,
    @Valid Cursor after
) {
  public record Cursor(@NotNull LocalDateTime at, @NotNull UUID id) {}

  @AssertTrue(message = "Provide either before or after cursor, not both")
  public boolean isCursorValid() { return before == null || after == null; }
}
