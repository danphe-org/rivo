package com.danphe.rivo.common.message;

import java.util.List;

public record MessageConversationPageDomain(
    List<MessageConversationDomain> conversations,
    boolean hasMore
) {}
