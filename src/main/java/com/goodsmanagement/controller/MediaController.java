package com.goodsmanagement.controller;

import com.goodsmanagement.model.Category;
import com.goodsmanagement.model.Product;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.ProductRepository;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves uploaded category and product photos directly from the database.
 */
@RestController
@RequestMapping("/media")
public class MediaController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public MediaController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<byte[]> categoryImage(@PathVariable Long id) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null || category.getImageData() == null || category.getImageData().length == 0) {
            return ResponseEntity.notFound().build();
        }
        return buildImageResponse(category.getImageData(), category.getImageContentType());
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<byte[]> productImage(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null || product.getImageData() == null || product.getImageData().length == 0) {
            return ResponseEntity.notFound().build();
        }
        return buildImageResponse(product.getImageData(), product.getImageContentType());
    }

    private ResponseEntity<byte[]> buildImageResponse(byte[] data, String contentType) {
        MediaType mediaType = MediaType.IMAGE_PNG;
        if (contentType != null && !contentType.isBlank()) {
            try {
                mediaType = MediaType.parseMediaType(contentType);
            } catch (IllegalArgumentException ignored) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }
        }
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS))
                .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                .body(data);
    }
}
