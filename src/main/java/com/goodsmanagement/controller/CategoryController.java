package com.goodsmanagement.controller;

import com.goodsmanagement.model.Category;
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
 * Category management controller with photo upload/URL support (mirrors ManageCategory).
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private static final long MAX_IMAGE_BYTES = 2 * 1024 * 1024;

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String listCategories(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("categories", categoryRepository.findAllByOrderByIdAsc());
        Category formCategory = editId != null
                ? categoryRepository.findById(editId).orElse(new Category())
                : new Category();
        model.addAttribute("formCategory", formCategory);
        model.addAttribute("isEdit", formCategory.getId() != null);
        return "categories";
    }

    @PostMapping
    public String saveOrUpdateCategory(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        if (!StringUtils.hasText(name)) {
            redirectAttributes.addFlashAttribute("error", "Category name is required.");
            return "redirect:/categories" + (id != null ? "?editId=" + id : "");
        }

        String trimmedName = name.trim();
        Category category;
        if (id == null) {
            if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
                redirectAttributes.addFlashAttribute("error", "Category already exists.");
                return "redirect:/categories";
            }
            category = new Category();
        } else {
            category = categoryRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Category not found."));
        }

        category.setName(trimmedName);

        try {
            applyImage(category, imageFile, imageUrl);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/categories" + (id != null ? "?editId=" + id : "");
        }

        categoryRepository.save(category);
        redirectAttributes.addFlashAttribute("success",
                id == null ? "Category added successfully." : "Category updated successfully.");
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (productRepository.existsByCategoryId(id)) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete category because products still reference it.");
            return "redirect:/categories";
        }
        categoryRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Category deleted.");
        return "redirect:/categories";
    }

    private void applyImage(Category category, MultipartFile imageFile, String imageUrl) {
        if (imageFile != null && !imageFile.isEmpty()) {
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
                throw new IllegalArgumentException("Please upload a valid image file (PNG, JPG, WebP, SVG).");
            }
            if (imageFile.getSize() > MAX_IMAGE_BYTES) {
                throw new IllegalArgumentException("Category photo must be 2 MB or smaller.");
            }
            try {
                category.setImageData(imageFile.getBytes());
                category.setImageContentType(contentType);
                category.setImageUrl(null);
            } catch (IOException ex) {
                throw new IllegalArgumentException("Failed to read uploaded category photo.");
            }
        } else if (StringUtils.hasText(imageUrl)) {
            String trimmedUrl = imageUrl.trim();
            if (!trimmedUrl.equals(category.getImageUrl())) {
                category.setImageData(null);
                category.setImageContentType(null);
                category.setImageUrl(trimmedUrl);
            }
        }
    }
}
