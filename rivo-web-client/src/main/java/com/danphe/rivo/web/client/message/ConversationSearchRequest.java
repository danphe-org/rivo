package com.danphe.rivo.web.client.message;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ConversationSearchRequest(
    @Min(1) @Max(50) int limit,
    @Valid MessageSearchRequest.Cursor before
) {}
