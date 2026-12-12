package com.danphe.rivo.common.library.base.filter;

import com.danphe.rivo.common.library.util.string.StringUtils;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AbstractFilter implements Filter {
  @Size(max = 100)
  protected String id;
  @Size(max = 100)
  protected List<String> ids;
  @Min(1)
  @Max(100)
  protected int pageSize = 10;
  @Min(1)
  @Max(1000)
  protected int pageNumber = 1;
  protected Boolean delete = false;

  protected String sortField;
  protected String sortOrder;
  protected Boolean active = true;
  @Size(max = 200)
  protected String searchParameter;

  public String getSortColumn() {
    return "created_on";
  }

  public String getSortDirection() {
    if ("ASC".equalsIgnoreCase(sortOrder)) {
      return "ASC";
    }
    return "DESC";
  }

  public String getSearchParameter() {
    if (!StringUtils.isBlankOrNull(searchParameter)) {
      return "%" + searchParameter + "%";
    }
    return searchParameter;
  }

  public int getOffset() {
    int page = Math.max(1, pageNumber);
    return (page - 1) * Math.max(1, pageSize);
  }
}
