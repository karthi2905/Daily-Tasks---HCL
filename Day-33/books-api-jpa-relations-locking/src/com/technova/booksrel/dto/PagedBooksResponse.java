package com.technova.booksrel.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PagedBooksResponse(
        List<BookResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        String sort
) {
    public static PagedBooksResponse from(Page<BookResponse> pageResult) {
        return new PagedBooksResponse(
                pageResult.getContent(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.getSort().toString()
        );
    }
}
