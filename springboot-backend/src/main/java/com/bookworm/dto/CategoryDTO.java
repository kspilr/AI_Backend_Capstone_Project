package com.bookworm.dto;

public class CategoryDTO {

    public record CategoryResponse(
            Long id,
            String name,
            String description
    ) {}
}
