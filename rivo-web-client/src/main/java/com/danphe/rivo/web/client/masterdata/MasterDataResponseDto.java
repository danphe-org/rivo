package com.danphe.rivo.web.client.masterdata;

import com.danphe.rivo.common.masterdata.MasterDataDomain;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MasterDataResponseDto(
    String id,
    String title,
    String code,
    LocalDateTime createdOn,
    LocalDateTime modifiedOn,
    boolean active
) {
  public static MasterDataResponseDto from(MasterDataDomain domain) {
    if (domain == null) return null;
    return new MasterDataResponseDto(
        domain.getId(),
        domain.getTitle(),
        domain.getCode(),
        domain.getCreatedOn(),
        domain.getLastModifiedOn(),
        domain.isActive()
    );
  }
}
