package com.brunochafloque.gym_management_backend.shared.infrastructure.pagination;

import com.brunochafloque.gym_management_backend.shared.application.pagination.PageQuery;
import com.brunochafloque.gym_management_backend.shared.application.pagination.PageResult;
import com.brunochafloque.gym_management_backend.shared.application.pagination.SortCriterion;
import com.brunochafloque.gym_management_backend.shared.application.pagination.SortDirection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class SpringPaginationMapper {

  private SpringPaginationMapper() {
  }

  public static PageQuery toPageQuery(Pageable pageable) {
    List<SortCriterion> sort = pageable.getSort().stream().map(
        order -> new SortCriterion(order.getProperty(),
            order.isAscending() ? SortDirection.ASC : SortDirection.DESC)).toList();
    return new PageQuery(pageable.getPageNumber(), pageable.getPageSize(), sort);
  }

  public static Pageable toPageable(PageQuery pageQuery) {
    List<Sort.Order> orders = pageQuery.sort().stream().map(criterion -> new Sort.Order(
        criterion.direction() == SortDirection.ASC ? Sort.Direction.ASC : Sort.Direction.DESC,
        criterion.property())).toList();
    Sort sort = orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    return PageRequest.of(pageQuery.page(), pageQuery.size(), sort);
  }

  public static <T> PageResult<T> toPageResult(Page<T> page) {
    return new PageResult<>(page.getContent(), page.getNumber(), page.getSize(),
        page.getTotalElements(), page.getTotalPages());
  }
}
