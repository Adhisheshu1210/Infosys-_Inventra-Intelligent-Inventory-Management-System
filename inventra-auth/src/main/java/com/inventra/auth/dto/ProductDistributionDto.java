package com.inventra.auth.dto;

import java.util.List;

public class ProductDistributionDto {
    private List<CategoryCountDto> categories;

    public ProductDistributionDto() {
    }

    public ProductDistributionDto(List<CategoryCountDto> categories) {
        this.categories = categories;
    }

    public List<CategoryCountDto> getCategories() {
        return categories;
    }

    public void setCategories(List<CategoryCountDto> categories) {
        this.categories = categories;
    }
}
