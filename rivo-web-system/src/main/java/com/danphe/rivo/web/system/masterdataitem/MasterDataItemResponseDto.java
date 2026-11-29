package com.danphe.rivo.web.system.masterdataitem;

import com.danphe.rivo.common.masterdataitem.MasterDataItemDomain;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MasterDataItemResponseDto(
    String id,
    String masterDataId,
    String title,
    String code,
    String description,
    LocalDateTime createdOn,
    LocalDateTime modifiedOn,
    String createdBy,
    String modifiedBy,
    boolean active,
    boolean deleted
) {
  public static MasterDataItemResponseDto from(MasterDataItemDomain domain) {
    if (domain == null) return null;
    return new MasterDataItemResponseDto(
        domain.getId(),
        domain.getMasterDataId(),
        domain.getTitle(),
        domain.getCode(),
        domain.getDescription(),
        domain.getCreatedOn(),
        domain.getLastModifiedOn(),
        domain.getCreatedBy(),
        domain.getLastModifiedBy(),
        domain.isActive(),
        domain.isDeleted()
    );
  }
}
