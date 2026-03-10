package com.fsa.franchise.product_service.service.serviceImpl;

import com.fsa.franchise.product_service.dto.request.ProductAvailabilityRequest;
import com.fsa.franchise.product_service.dto.response.*;
import com.fsa.franchise.product_service.entity.VariantIngredient;
import com.fsa.franchise.product_service.entity.Product.ProductStatus;
import com.fsa.franchise.product_service.entity.ProductVariant.VariantStatus;
import com.fsa.franchise.product_service.mapper.IngredientMapper;
import com.fsa.franchise.product_service.mapper.ProductDetailMapper;
import com.fsa.franchise.product_service.repository.VariantIngredientRepository;
import lombok.RequiredArgsConstructor;
import com.fsa.franchise.product_service.dto.request.ProductUpdateRequest;
import com.fsa.franchise.product_service.entity.Category;
import com.fsa.franchise.product_service.entity.Product;
import com.fsa.franchise.product_service.exception.ResourceNotFoundException;
import com.fsa.franchise.product_service.mapper.ProductMapper;
import com.fsa.franchise.product_service.repository.CategoryRepository;
import com.fsa.franchise.product_service.repository.ProductRepository;
import com.fsa.franchise.product_service.service.ProductService;
import com.fsa.franchise.product_service.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fsa.franchise.product_service.dto.request.ProductCreateRequest;
import com.fsa.franchise.product_service.entity.ProductVariant;
import com.fsa.franchise.product_service.exception.DuplicateResourceException;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

        private final ProductRepository productRepository;
        private final CategoryRepository categoryRepository;
        private final ProductMapper productMapper;
        private final ProductDetailMapper productDetailMapper; // mapper mới
        private final VariantIngredientRepository variantIngredientRepository;
        private final IngredientMapper ingredientMapper;

        @Override
        @Transactional(readOnly = true)
        public Page<ProductResponse> getListProducts(String keyword, UUID categoryId, String status,
                        Pageable pageable) {
                Specification<Product> spec = ProductSpecification.filterProducts(keyword, categoryId, status);

                Page<Product> productPage = productRepository.findAll(spec, pageable);

                return productPage.map(productMapper::toResponse);
        }

        @Override
        @Transactional(readOnly = true)
        public ProductResponse getProductDetail(UUID id) {
                Product product = productRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

                return productMapper.toResponse(product);
        }

        @Override
        @Transactional
        public ProductResponse updateProduct(UUID id, ProductUpdateRequest request) {
                Product existingProduct = productRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

                if (!existingProduct.getName().equals(request.getName())) {
                        if (productRepository.existsByNameAndIdNot(request.getName(), id)) {
                                throw new RuntimeException("Product name already exists!");
                        }
                        existingProduct.setSlug(generateSlug(request.getName()));
                }

                if (request.getCategoryId() != null
                                && !existingProduct.getCategory().getId().equals(request.getCategoryId())) {
                        Category newCategory = categoryRepository.findById(request.getCategoryId())
                                        .orElseThrow(() -> new RuntimeException("Category not found"));
                        existingProduct.setCategory(newCategory);
                }

                productMapper.updateEntityFromRequest(request, existingProduct);

                Product updatedProduct = productRepository.save(existingProduct);

                // 6. TODO: Call Kafka event để trigger PostgreSQL REFRESH MATERIALIZED VIEW
                // (Cập nhật CQRS read model)

                return productMapper.toResponse(updatedProduct);
        }

        @Override
        @Transactional
        public void deleteProduct(UUID id) {

                Product product = productRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

                product.setDeletedAt(LocalDateTime.now());
                product.setStatus(ProductStatus.INACTIVE);

                productRepository.save(product);
        }

        @Override
        @Transactional
        public ProductResponse assignCategory(UUID productId, UUID categoryId) {
                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Product not found with id: " + productId));

                Category category = categoryRepository.findById(categoryId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Category not found with id: " + categoryId));

                product.setCategory(category);

                return productMapper.toResponse(productRepository.save(product));
        }

        private String generateSlug(String input) {
                String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
                Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
                return pattern.matcher(normalized)
                                .replaceAll("")
                                .toLowerCase()
                                .replaceAll("đ", "d")
                                .replaceAll("[^a-z0-9]+", "-")
                                .replaceAll("^-|-$", "");
        }

        @Override
        @Transactional
        public ProductCreateResponse createProduct(ProductCreateRequest request) {

                Category category = categoryRepository.findById(request.getCategoryId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Category not found with id: " + request.getCategoryId()));

                if (productRepository.existsByName(request.getName())) {
                        throw new DuplicateResourceException("Product name already exists!");
                }

                Product product = Product.builder()
                                .name(request.getName())
                                .slug(generateSlug(request.getName()))
                                .description(request.getDescription())
                                .imageUrl(request.getImageUrl())
                                .category(category)
                                .status(ProductStatus.ACTIVE)
                                .build();

                product.setVariants(
                                request.getVariants().stream()
                                                .map(v -> ProductVariant.builder()
                                                                .product(product)
                                                                .sku(generateSku(category, request.getName(),
                                                                                v.getName()))
                                                                .name(v.getName())
                                                                .price(v.getPrice())
                                                                .isDefault(v.isDefault())
                                                                .status(VariantStatus.ACTIVE)
                                                                .build())
                                                .collect(Collectors.toList()));

                Product savedProduct = productRepository.save(product);

                return productDetailMapper.toCreateResponse(savedProduct);
        }

        private String generateSku(Category category, String productName, String variantName) {
                String categoryCode = getInitials(category.getName());
                String productCode = getInitials(productName);
                String sizeCode = mapSizeCode(variantName); // S/M/L

                String uniqueNumber = String.valueOf(System.currentTimeMillis()).substring(10);

                return categoryCode + "-" + productCode + "-" + sizeCode + "-" + uniqueNumber;
        }

        private String getInitials(String input) {
                return Arrays.stream(input.split("\\s+"))
                                .map(word -> word.substring(0, 1).toUpperCase())
                                .collect(Collectors.joining());
        }

        private String mapSizeCode(String variantName) {
                String normalized = variantName.toLowerCase();
                if (normalized.contains("nhỏ"))
                        return "S";
                if (normalized.contains("vừa"))
                        return "M";
                if (normalized.contains("lớn"))
                        return "L";
                return "X"; // fallback neu ko khop
        }

        @Override
        public ProductResponse updateProductImage(UUID productId, String imageUrl) {
                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

                product.setImageUrl(imageUrl);
                product.setUpdatedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));

                productRepository.save(product);

                return productMapper.toResponse(product);

        }

        @Override
        @Transactional
        public ProductAvailabilityResponse updateProductAvailability(UUID id, ProductAvailabilityRequest request) {
                Product existingProduct = productRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

                ProductStatus newStatus = request.getIsAvailable() ? ProductStatus.ACTIVE : ProductStatus.INACTIVE;

                existingProduct.setStatus(newStatus);
                productRepository.save(existingProduct);

                return ProductAvailabilityResponse.builder()
                                .id(existingProduct.getId())
                                .isAvailable(request.getIsAvailable())
                                .build();
        }

        @Override
        @Transactional(readOnly = true)
        public ProductIngredientsResponse getIngredientsByProduct(UUID productId) {

                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Product not found with id: " + productId));

                List<VariantDTO> variantDTOs = product.getVariants()
                                .stream()
                                .map(variant -> {

                                        List<VariantIngredient> variantIngredients = variantIngredientRepository
                                                        .findByVariantId(variant.getId());

                                        List<IngredientDTO> ingredientDTOs = variantIngredients
                                                        .stream()
                                                        .map(ingredientMapper::toIngredientDTO)
                                                        .toList();

                                        return VariantDTO.builder()
                                                        .variantId(variant.getId())
                                                        .variantName(variant.getName())
                                                        .sku(variant.getSku())
                                                        .price(variant.getPrice())
                                                        .ingredients(ingredientDTOs)
                                                        .build();
                                })
                                .toList();

                return ProductIngredientsResponse.builder()
                                .productId(product.getId())
                                .productName(product.getName())
                                .variants(variantDTOs)
                                .build();
        }
}