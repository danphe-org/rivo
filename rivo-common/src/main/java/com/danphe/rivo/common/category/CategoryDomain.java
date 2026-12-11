package com.danphe.rivo.common.category;

import java.util.List;

public record CategoryDomain(Category category, List<Activity> items) {}
