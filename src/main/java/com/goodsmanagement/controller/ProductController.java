package com.goodsmanagement.controller;

import com.goodsmanagement.model.Category;
import com.goodsmanagement.model.Product;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.ProductRepository;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Product inventory controller with photo upload/URL support (mirrors ManageProduct).
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    private static final long MAX_IMAGE_BYTES = 2 * 1024 * 1024;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public String listProducts(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("products", productRepository.findAllByOrderByIdAsc());
        model.addAttribute("categories", categoryRepository.findAllByOrderByIdAsc());
        Product formProduct = editId != null
                ? productRepository.findById(editId).orElse(new Product())
                : new Product();
        model.addAttribute("formProduct", formProduct);
        model.addAttribute("isEdit", formProduct.getId() != null);
        return "products";
    }

    @PostMapping
    public String saveOrUpdateProduct(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false, defaultValue = "0") Integer addQuantity,
            @RequestParam Integer price,
            @RequestParam String description,
            @RequestParam Long categoryId,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {

        if (!StringUtils.hasText(name) || !StringUtils.hasText(description) || price == null || price < 1 || categoryId == null) {
            redirectAttributes.addFlashAttribute("error", "All product fields are required and price must be positive.");
            return "redirect:/products" + (id != null ? "?editId=" + id : "");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Selected category not found."));

        Product product;
        if (id == null) {
            if (quantity == null || quantity < 0) {
                redirectAttributes.addFlashAttribute("error", "Initial quantity must be 0 or greater.");
                return "redirect:/products";
            }
            product = new Product();
            product.setQuantity(quantity);
        } else {
            product = productRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found."));
            int delta = addQuantity != null ? addQuantity : 0;
            int updatedQuantity = product.getQuantity() + delta;
            if (updatedQuantity < 0) {
                redirectAttributes.addFlashAttribute("error", "Resulting stock quantity cannot be negative.");
                return "redirect:/products?editId=" + id;
            }
            product.setQuantity(updatedQuantity);
        }

        product.setName(name.trim());
        product.setPrice(price);
        product.setDescription(description.trim());
        product.setCategory(category);

        try {
            applyImage(product, imageFile, imageUrl);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/products" + (id != null ? "?editId=" + id : "");
        }

        productRepository.save(product);
        redirectAttributes.addFlashAttribute("success",
                id == null ? "Product added successfully." : "Product updated successfully.");
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Product deleted.");
        return "redirect:/products";
    }

    private void applyImage(Product product, MultipartFile imageFile, String imageUrl) {
        if (imageFile != null && !imageFile.isEmpty()) {
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
                throw new IllegalArgumentException("Please upload a valid image file (PNG, JPG, WebP, SVG).");
            }
            if (imageFile.getSize() > MAX_IMAGE_BYTES) {
                throw new IllegalArgumentException("Product photo must be 2 MB or smaller.");
            }
            try {
                product.setImageData(imageFile.getBytes());
                product.setImageContentType(contentType);
                product.setImageUrl(null);
            } catch (IOException ex) {
                throw new IllegalArgumentException("Failed to read uploaded product photo.");
            }
        } else if (StringUtils.hasText(imageUrl)) {
            String trimmedUrl = imageUrl.trim();
            if (!trimmedUrl.equals(product.getImageUrl())) {
                product.setImageData(null);
                product.setImageContentType(null);
                product.setImageUrl(trimmedUrl);
            }
        }
    }
}
