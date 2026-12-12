package com.danphe.rivo.common.message;

import java.util.List;

public record ChatMessagePageDomain(List<ChatMessageDomain> messages, boolean hasMore) {}
