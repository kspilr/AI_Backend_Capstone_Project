package com.bookworm.dto;

public class BrandDTO {

    public record BrandResponse(
            Long id,
            String name,
            String description
    ) {}
}
