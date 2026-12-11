package com.danphe.rivo.web.client.category;

import com.danphe.rivo.common.category.Activity;

public record ActivityResponseDto(String code, String title, String description) {

  public static ActivityResponseDto from(Activity activity) {
    return new ActivityResponseDto(activity.getCode(), activity.getTitle(), activity.getDescription());
  }
}
