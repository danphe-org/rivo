package com.danphe.rivo.web.client.matchrequest;

import com.danphe.rivo.common.library.base.filter.AbstractFilter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class OpponentResponseFilter extends AbstractFilter {

  @Override
  @Min(1)
  @Max(100)
  public int getPageSize() {
    return super.getPageSize();
  }

  @Override
  @Min(1)
  @Max(1_000_000)
  public int getPageNumber() {
    return super.getPageNumber();
  }
}
