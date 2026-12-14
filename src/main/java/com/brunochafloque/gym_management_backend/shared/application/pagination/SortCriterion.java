package com.brunochafloque.gym_management_backend.shared.application.pagination;

public record SortCriterion(String property, SortDirection direction) {

  public SortCriterion {
    if (property == null || property.isBlank()) {
      throw new IllegalArgumentException("Sort property must not be null or blank");
    }
    if (direction == null) {
      throw new IllegalArgumentException("Sort direction must not be null");
    }
  }
}
