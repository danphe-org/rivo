package com.danphe.rivo.service.internal.matchrequest.validator;

import com.danphe.rivo.common.category.Activity;
import com.danphe.rivo.common.category.Category;
import com.danphe.rivo.common.library.base.exception.AppException;
import org.springframework.stereotype.Component;

@Component
public class MatchRequestCatalogValidator {

  public record ValidatedResult(String category, String game) {}

  public ValidatedResult validate(String categoryInput, String gameInput) {
    if (categoryInput == null || categoryInput.isBlank()) {
      throw new AppException("Category is required");
    }
    if (gameInput == null || gameInput.isBlank()) {
      throw new AppException("Game is required");
    }

    Category category = Category.fromString(categoryInput);
    if (category == null) {
      throw new AppException("Invalid category: '" + categoryInput + "'. Use SPORTS or E_SPORTS.");
    }

    Activity activity = Activity.find(category, gameInput)
        .orElseThrow(() -> new AppException("Invalid game: '" + gameInput
            + "'. Game must be listed under category '" + category.getCode() + "'."));
    return new ValidatedResult(category.getCode(), activity.getTitle());
  }
}
