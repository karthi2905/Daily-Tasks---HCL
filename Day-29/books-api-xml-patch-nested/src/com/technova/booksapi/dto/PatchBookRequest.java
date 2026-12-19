package com.technova.booksapi.dto;

/**
 * Partial update payload for PATCH /books/{id}: only non-null fields are updated.
 */
public record PatchBookRequest(
        String title,
        String genre,
        Integer publishedYear,
        Boolean available
) {
}
