package com.danphe.rivo.common.category;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Activity {
  FUTSAL(Category.SPORTS, "Futsal", "5v5 or 6v6 indoor/outdoor futsal"),
  FOOTBALL(Category.SPORTS, "Football", "Standard 11v11 association football"),
  BASKETBALL(Category.SPORTS, "Basketball", "Full-court or 3v3 basketball"),
  CRICKET(Category.SPORTS, "Cricket", "Box cricket, T20, and outdoor cricket"),
  BADMINTON(Category.SPORTS, "Badminton", "Singles and doubles badminton"),
  VALORANT(Category.E_SPORTS, "Valorant", "5v5 tactical character-based shooter"),
  CS2(Category.E_SPORTS, "Counter-Strike 2", "Competitive FPS shooter"),
  DOTA2(Category.E_SPORTS, "Dota 2", "MOBA team strategy game"),
  PUBG_MOBILE(Category.E_SPORTS, "PUBG Mobile", "Battle royale survival shooter"),
  MLBB(Category.E_SPORTS, "Mobile Legends", "5v5 mobile MOBA");

  private final Category category;
  private final String title;
  private final String description;

  public String getCode() {
    return name();
  }

  public static List<Activity> list(Category category) {
    return forCategory(category).sorted(Comparator.comparing(Activity::getTitle)).toList();
  }

  public static Optional<Activity> find(Category category, String value) {
    String input = value.trim();
    return forCategory(category)
        .filter(activity -> activity.getCode().equalsIgnoreCase(input) || activity.title.equalsIgnoreCase(input))
        .findFirst();
  }

  private static Stream<Activity> forCategory(Category category) {
    return Arrays.stream(values()).filter(activity -> activity.category == category);
  }
}
