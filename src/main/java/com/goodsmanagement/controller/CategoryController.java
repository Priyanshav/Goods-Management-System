package com.goodsmanagement.controller;

import com.goodsmanagement.model.Category;
import com.goodsmanagement.repository.CategoryRepository;
import com.goodsmanagement.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Category management controller (mirrors ManageCategory).
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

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
            RedirectAttributes redirectAttributes) {
        if (!StringUtils.hasText(name)) {
            redirectAttributes.addFlashAttribute("error", "Category name is required.");
            return "redirect:/categories" + (id != null ? "?editId=" + id : "");
        }

        String trimmedName = name.trim();
        if (id == null) {
            if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
                redirectAttributes.addFlashAttribute("error", "Category already exists.");
                return "redirect:/categories";
            }
            Category category = new Category();
            category.setName(trimmedName);
            categoryRepository.save(category);
            redirectAttributes.addFlashAttribute("success", "Category added successfully.");
        } else {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Category not found."));
            category.setName(trimmedName);
            categoryRepository.save(category);
            redirectAttributes.addFlashAttribute("success", "Category updated successfully.");
        }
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
}
