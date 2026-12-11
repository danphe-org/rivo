package com.danphe.rivo.service.api;

import com.danphe.rivo.common.category.Activity;
import com.danphe.rivo.common.category.CategoryDomain;
import java.util.List;

public interface CategoryService {

  List<CategoryDomain> getAll(boolean includeItems);

  CategoryDomain getByCode(String code);

  List<Activity> getItemsByCategory(String code);
}
