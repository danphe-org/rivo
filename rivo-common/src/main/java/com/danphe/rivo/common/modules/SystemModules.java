package com.danphe.rivo.common.modules;

import lombok.Getter;

@Getter
public enum SystemModules {
  USER("users"),
  MATCH_REQUEST("match_requests");

  private final String entity;

  SystemModules(String entity) {
    this.entity = entity;
  }
}
