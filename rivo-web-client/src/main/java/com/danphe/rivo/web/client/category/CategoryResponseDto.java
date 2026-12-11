package com.danphe.rivo.web.client.category;

import com.danphe.rivo.common.category.Category;
import com.danphe.rivo.common.category.CategoryDomain;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CategoryResponseDto(
    String code,
    String name,
    String slug,
    String description,
    List<ActivityResponseDto> items
) {
  public static CategoryResponseDto from(CategoryDomain domain) {
    Category category = domain.category();
    List<ActivityResponseDto> items = domain.items() == null
        ? null : domain.items().stream().map(ActivityResponseDto::from).toList();
    return new CategoryResponseDto(category.getCode(), category.getTitle(), category.getSlug(),
        category.getDescription(), items);
  }
}
