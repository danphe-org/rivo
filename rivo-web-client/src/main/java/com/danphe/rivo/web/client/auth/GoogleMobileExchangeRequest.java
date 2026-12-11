package com.danphe.rivo.web.client.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record GoogleMobileExchangeRequest(
    @NotBlank @Size(min = 43, max = 43) @Pattern(regexp = "[A-Za-z0-9_-]{43}") String ticket,
    @NotBlank @Size(min = 43, max = 128) @Pattern(regexp = "[A-Za-z0-9._~-]{43,128}") String codeVerifier
) {}
