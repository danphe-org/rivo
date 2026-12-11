package com.danphe.rivo.common.category;

import java.util.Locale;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Category {
  E_SPORTS("E-Sports", "e-sports", "Electronic sports and competitive video gaming"),
  SPORTS("Sports", "sports", "Physical outdoor and indoor sports");

  private final String title;
  private final String slug;
  private final String description;

  public String getCode() {
    return name();
  }

  public static Category fromString(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    String trimmed = value.trim();
    String normalized = trimmed.toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
    for (Category category : values()) {
      if (category.name().equals(normalized)
          || category.title.equalsIgnoreCase(trimmed)
          || category.slug.equalsIgnoreCase(trimmed)) {
        return category;
      }
    }
    return null;
  }
}
