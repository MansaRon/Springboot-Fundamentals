package co.za.ecommerce.api.impl;

import co.za.ecommerce.api.ProductAPI;
import co.za.ecommerce.config.AppConstants;
import co.za.ecommerce.dto.api.ProductDTOAllApiResource;
import co.za.ecommerce.dto.api.ProductDTOApiResource;
import co.za.ecommerce.dto.api.ProductDTOListApiResource;
import co.za.ecommerce.dto.api.RatingDTOApiResource;
import co.za.ecommerce.dto.product.ProductDTO;
import co.za.ecommerce.dto.product.RatingDTO;
import co.za.ecommerce.security.UserPrincipal;
import co.za.ecommerce.validation.ValidObjectId;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static java.time.Instant.now;

@Slf4j
@RestController
@CrossOrigin("*")
@RequiredArgsConstructor
@RequestMapping("api/v1/products")
public class ProductApIImpl extends API implements ProductAPI {

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDTOApiResource> createProduct(@RequestPart("product") @Valid String productJson, @RequestPart("images") @Valid List<MultipartFile> imageFiles) throws IOException {
        log.info("ResponseEntity<ProductDTOApiResource> createProduct(@RequestPart(\"product\") @Valid String productJson, @RequestPart(\"images\") @Valid List<MultipartFile> imageFiles)");
        ProductDTO productDTO = jsonMapper.readValue(productJson, ProductDTO.class);
        return ResponseEntity.ok(
                ProductDTOApiResource.builder()
                        .timestamp(now())
                        .data(productService.addProduct(productDTO, imageFiles))
                        .message("Product Added")
                        .status(String.valueOf(HttpStatus.CREATED))
                        .statusCode(HttpStatus.CREATED.value())
                        .build()
        );
    }

    @Override
    @PermitAll
    @GetMapping
    public ResponseEntity<ProductDTOAllApiResource> getAllProducts(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer page,
            @RequestParam(name = "size", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer size,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "category", required = false) String category
    ) {
        return ResponseEntity.ok(
                ProductDTOAllApiResource.builder()
                        .timestamp(now())
                        .data(productService.getAllPosts(page, size, sortBy, sortOrder, search, category))
                        .message("All Products retrieved")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PermitAll
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTOApiResource> getProduct(@PathVariable @ValidObjectId String id) {
        log.trace("public ResponseEntity<ProductDTOApiResource> getProduct(@PathVariable String id)");
        return ResponseEntity.ok(
                ProductDTOApiResource.builder()
                        .timestamp(now())
                        .data(productService.getProduct(id))
                        .message("Product Retrieved")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PermitAll
    @GetMapping("/category/{category}")
    public ResponseEntity<ProductDTOAllApiResource> getProductsByCategory(
            @PathVariable String category,
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ) {
        log.trace("public ResponseEntity<ProductDTOAllApiResource> getProductsByCategory(@PathVariable String category)");
        return ResponseEntity.ok(
                ProductDTOAllApiResource.builder()
                        .timestamp(now())
                        .data(productService.getProductByCategory(category, pageNumber, pageSize, sortBy, sortOrder))
                        .message("List of products with keyword " + category + ".")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PermitAll
    @GetMapping("/title/{title}")
    public ResponseEntity<ProductDTOAllApiResource> getProductsByTitle(
            @PathVariable String title,
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCTS_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ) {
        log.trace("public ResponseEntity<ProductDTOAllApiResource> getProductsByTitle(@PathVariable String title)");
        return ResponseEntity.ok(
                ProductDTOAllApiResource.builder()
                        .timestamp(now())
                        .data(productService.getProductByTitle(title, pageNumber, pageSize, sortBy, sortOrder))
                        .message("List of products with keyword " + title + ".")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(value = "/list", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDTOListApiResource> createListProduct(
            @RequestPart("product") @Valid String productJson,
            @RequestPart("images") @Valid List<MultipartFile> imageFiles) throws IOException {
        log.trace("public ResponseEntity<ProductDTOListApiResource> createListProduct(@RequestPart(product) @Valid String productJson, @RequestPart(images) @Valid List<MultipartFile> imageFiles) throws IOException");
        List<ProductDTO> productDTO = jsonMapper.readValue(productJson, new TypeReference<>() {});
        return ResponseEntity.ok(
                ProductDTOListApiResource.builder()
                        .timestamp(now())
                        .data(productService.addMultipleProducts(productDTO, imageFiles))
                        .message("Multiple Products Added")
                        .status(String.valueOf(HttpStatus.CREATED))
                        .statusCode(HttpStatus.CREATED.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping(value = "/product/{productId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDTOApiResource> updateProduct(
            @PathVariable @ValidObjectId String productId,
            @RequestPart("product") @Valid String productJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> imageFiles) throws IOException {
        log.trace("public ResponseEntity<ProductDTOApiResource> updateProduct(@PathVariable String productId, @RequestPart product)");
        ProductDTO productDTO = jsonMapper.readValue(productJson, ProductDTO.class);
        return ResponseEntity.ok(
                ProductDTOApiResource.builder()
                        .timestamp(now())
                        .data(productService.updateProduct(productId, productDTO, imageFiles))
                        .message("Product Updated.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/product/{productId}")
    public ResponseEntity<ProductDTOApiResource> deleteProduct(@PathVariable @ValidObjectId String productId) {
        log.trace("public ResponseEntity<ProductDTOApiResource> deleteProduct(@PathVariable String productId)");
        productService.deleteProduct(productId);
        return ResponseEntity.ok(
                ProductDTOApiResource.builder()
                        .timestamp(now())
                        .message("Product Deleted.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/product")
    public ResponseEntity<ProductDTOApiResource> deleteAllProduct() {
        log.trace("public ResponseEntity<ProductDTOApiResource> deleteAllProduct()");
        productService.deleteAllProducts();
        return ResponseEntity.ok(
                ProductDTOApiResource.builder()
                        .timestamp(now())
                        .message("All products deleted.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{productId}/reviews/{userId}")
    public ResponseEntity<RatingDTOApiResource> addReview(@RequestBody @Valid RatingDTO rating, @PathVariable @ValidObjectId String productId, @PathVariable @ValidObjectId String userId) {
        log.info("public ResponseEntity<RatingDTOApiResource> addReview(RatingDTO rating, @PathVariable String productId, @PathVariable String userId)");
        return ResponseEntity.ok(
                RatingDTOApiResource.builder()
                        .timestamp(now())
                        .data(productService.addRating(rating, productId, userId))
                        .message("Review added.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")
    @PostMapping("/{productId}/reviews")
    public ResponseEntity<RatingDTOApiResource> addMyReview(@RequestBody @Valid RatingDTO rating, @PathVariable @ValidObjectId String productId) {
        log.info("public ResponseEntity<RatingDTOApiResource> addMyReview(RatingDTO rating, @PathVariable String productId)");
        // Reviewer identity is taken from the authenticated principal, not the request —
        // a user can only ever post a review attributed to themselves.
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return ResponseEntity.ok(
                RatingDTOApiResource.builder()
                        .timestamp(now())
                        .data(productService.addRating(rating, productId, principal.getId().toString()))
                        .message("Review added.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PermitAll
    @GetMapping("/{productId}/reviews")
    public ResponseEntity<RatingDTOApiResource> getProductReviews(@PathVariable @ValidObjectId String productId) {
        log.info("public ResponseEntity<RatingDTOApiResource> getProductReviews(@PathVariable String productId)");
        return ResponseEntity.ok(
                RatingDTOApiResource.builder()
                        .timestamp(now())
                        .reviews(productService.getProductReviews(productId))
                        .message("Review retrieved.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")
    @PatchMapping("/{productId}/reviews/{userId}")
    public ResponseEntity<RatingDTOApiResource> updateRating(@RequestBody @Valid RatingDTO rating, @PathVariable @ValidObjectId String productId, @PathVariable @ValidObjectId String userId) {
        log.info("public ResponseEntity<RatingDTOApiResource> updateRating(RatingDTO rating, @PathVariable String productId, @PathVariable String userId)");
        return ResponseEntity.ok(
                RatingDTOApiResource.builder()
                        .timestamp(now())
                        .data(productService.updateRating(rating, productId, userId))
                        .message("Review updated.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")
    @DeleteMapping("/{productId}/reviews/{userId}")
    public ResponseEntity<RatingDTOApiResource> deleteRating(@PathVariable @ValidObjectId String productId, @PathVariable @ValidObjectId String userId) {
        log.info("public ResponseEntity<RatingDTOApiResource> deleteRating(@PathVariable String productId, @PathVariable String userId)");
        productService.deleteRating(productId, userId);
        return ResponseEntity.ok(
                RatingDTOApiResource.builder()
                        .timestamp(now())
                        .message("Review deleted.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }
}
