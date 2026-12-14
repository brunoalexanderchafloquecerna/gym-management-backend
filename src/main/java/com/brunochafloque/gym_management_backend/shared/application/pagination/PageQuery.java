package com.brunochafloque.gym_management_backend.shared.application.pagination;

import java.util.List;

public record PageQuery(int page, int size, List<SortCriterion> sort) {

  public PageQuery {
    if (page < 0) {
      throw new IllegalArgumentException("Page must not be negative");
    }
    if (size < 1) {
      throw new IllegalArgumentException("Page size must be greater than zero");
    }
    sort = sort == null ? List.of() : List.copyOf(sort);
  }
}
