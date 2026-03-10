package com.fsa.franchise.product_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductCreateRequest {

    @NotBlank(message = "Product name cannot be blank")
    @Size(max = 200, message = "Name must not exceed 200 characters")
    private String name;

    private String description;

    @NotNull(message = "Category ID is required")
    private UUID categoryId;

    private String imageUrl;

    // variants
    @NotNull(message = "At least one variant is required")
    private List<VariantRequest> variants;

    @Getter
    @Setter
    public static class VariantRequest {

        @NotBlank(message = "Variant name cannot be blank")
        private String name;

        @NotNull(message = "Price is required")
        private BigDecimal price;

        private boolean isDefault = false;
    }
}
