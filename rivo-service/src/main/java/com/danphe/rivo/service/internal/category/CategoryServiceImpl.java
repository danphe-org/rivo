package com.danphe.rivo.service.internal.category;

import com.danphe.rivo.common.category.Activity;
import com.danphe.rivo.common.category.Category;
import com.danphe.rivo.common.category.CategoryDomain;
import com.danphe.rivo.service.api.CategoryService;
import com.danphe.rivo.service.internal.category.usecase.CategoryGetAllUseCase;
import com.danphe.rivo.service.internal.category.usecase.CategoryGetByCodeUseCase;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl implements CategoryService {

  @Override
  public List<CategoryDomain> getAll(boolean includeItems) {
    return new CategoryGetAllUseCase().execute(null).stream()
        .map(category -> new CategoryDomain(category, includeItems ? Activity.list(category) : null))
        .toList();
  }

  @Override
  public CategoryDomain getByCode(String code) {
    return new CategoryDomain(new CategoryGetByCodeUseCase().execute(code), null);
  }

  @Override
  public List<Activity> getItemsByCategory(String code) {
    Category category = new CategoryGetByCodeUseCase().execute(code);
    return Activity.list(category);
  }
}
