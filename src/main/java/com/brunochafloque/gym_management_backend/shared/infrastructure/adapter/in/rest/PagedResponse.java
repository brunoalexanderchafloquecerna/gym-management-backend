package com.brunochafloque.gym_management_backend.shared.infrastructure.adapter.in.rest;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record PagedResponse<T>(@Schema(description = "Elements on this page") List<T> content,
                               @Schema(description = "Zero-based page index", example = "0") int page,
                               @Schema(description = "Requested page size", example = "10") int pageSize,
                               @Schema(description = "Total number of matching elements", example = "42") long totalElements,
                               @Schema(description = "Total number of pages", example = "5") int totalPages,
                               @Schema(description = "Whether this is the first page", example = "true") boolean first,
                               @Schema(description = "Whether this is the last page", example = "false") boolean last) {

  public static <T> PagedResponse<T> from(PageResult<T> page) {
    return new PagedResponse<>(page.content(), page.page(), page.size(), page.totalElements(),
        page.totalPages(), page.isFirst(), page.isLast());
  }
}
