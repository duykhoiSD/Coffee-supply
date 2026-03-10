package com.fsa.franchise.product_service.controller;

import com.fsa.franchise.product_service.dto.request.ProductAvailabilityRequest;
import com.fsa.franchise.product_service.dto.request.ProductCreateRequest;
import com.fsa.franchise.product_service.dto.request.UpdateImageRequest;
import com.fsa.franchise.product_service.dto.response.ProductCreateResponse;
import com.fsa.franchise.product_service.dto.response.ProductIngredientsResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.fsa.franchise.product_service.dto.request.ProductUpdateRequest;
import com.fsa.franchise.product_service.dto.response.ProductAvailabilityResponse;
import com.fsa.franchise.product_service.dto.response.ProductResponse;
import com.fsa.franchise.product_service.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * US01: Get list of products with search, filter and pagination
     * Actor: Admin, Manager
     */
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getListProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ProductResponse> response = productService.getListProducts(keyword, categoryId, status, pageable);

        return ResponseEntity.ok(response);
    }

    /**
     * Task 1: Implement API GET /api/products/{id} to return full product details
     * Đây là API lấy chi tiết sản phẩm
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductDetail(@PathVariable UUID id) {
        ProductResponse response = productService.getProductDetail(id);
        return ResponseEntity.ok(response);
    }

    /**
     * US05: Delete product
     * Actor: Admin
     * TODO: Gắn @PreAuthorize("hasRole('ADMIN')") sau khi ráp JWT Security
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable UUID id) {
        // Thực hiện xóa
        productService.deleteProduct(id);

        // Chuẩn bị Response theo đúng API Document
        Map<String, String> response = new HashMap<>();
        response.put("message", "Product deleted successfully");

        // Trả về mã 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductUpdateRequest request) {

        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(response);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProductCreateResponse> createProduct(
            @Valid @RequestBody ProductCreateRequest request) {

        ProductCreateResponse response = productService.createProduct(request);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/image")
    public ResponseEntity<ProductResponse> updateProductImage(
            @PathVariable UUID id,
            @RequestBody UpdateImageRequest request) {
        ProductResponse response = productService.updateProductImage(id, request.getImageUrl());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{productId}/category/{categoryId}")
    public ResponseEntity<ProductResponse> assignCategory(
            @PathVariable UUID productId,
            @PathVariable UUID categoryId) {

        ProductResponse response = productService.assignCategory(productId, categoryId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<ProductAvailabilityResponse> updateAvailability(
            @PathVariable UUID id,
            @Valid @RequestBody ProductAvailabilityRequest request) {

        ProductAvailabilityResponse response = productService.updateProductAvailability(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}/ingredients")
    public ProductIngredientsResponse getProductIngredients(@PathVariable UUID productId) {
        return productService.getIngredientsByProduct(productId);
    }

}
