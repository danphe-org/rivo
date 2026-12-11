package com.danphe.rivo.web.client.category;

import com.danphe.rivo.common.library.base.rest.RestResponse;
import com.danphe.rivo.service.api.CategoryService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client/categories")
public class CategoryController {

  private final CategoryService service;

  public CategoryController(CategoryService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<?> getAll(@RequestParam(required = false, defaultValue = "false") boolean includeItems) {
    List<CategoryResponseDto> response = service.getAll(includeItems).stream()
        .map(CategoryResponseDto::from)
        .toList();
    return RestResponse.ok(response);
  }

  @GetMapping("/tree")
  public ResponseEntity<?> getTree() {
    return getAll(true);
  }

  @GetMapping("/{code}")
  public ResponseEntity<?> getByCode(@PathVariable String code) {
    return RestResponse.ok(CategoryResponseDto.from(service.getByCode(code)));
  }

  @GetMapping("/{code}/items")
  public ResponseEntity<?> getItemsByCategory(@PathVariable String code) {
    List<ActivityResponseDto> response = service.getItemsByCategory(code).stream()
        .map(ActivityResponseDto::from)
        .toList();
    return RestResponse.ok(response);
  }
}
