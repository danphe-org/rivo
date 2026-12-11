package com.danphe.rivo.web.client.security;

import java.io.Serializable;

record MobileOAuthContext(String appState, String codeChallenge) implements Serializable {}
