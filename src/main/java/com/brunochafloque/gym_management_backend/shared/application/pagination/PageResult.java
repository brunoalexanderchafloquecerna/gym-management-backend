package com.brunochafloque.gym_management_backend.shared.application.pagination;

import java.util.List;
import java.util.function.Function;

public record PageResult<T>(List<T> content, int page, int size, long totalElements,
                            int totalPages) {

  public PageResult {
    content = List.copyOf(content);
  }

  public boolean isFirst() {
    return page == 0;
  }

  public boolean isLast() {
    return totalPages == 0 || page >= totalPages - 1;
  }

  public <R> PageResult<R> map(Function<? super T, R> mapper) {
    return new PageResult<>(content.stream().map(mapper).toList(), page, size, totalElements,
        totalPages);
  }
}
