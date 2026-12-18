package com.materialmitra.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record ApiPage<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int number,
        int size) {

    public static <T> ApiPage<T> of(Page<T> page) {
        return new ApiPage<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize());
    }
}
