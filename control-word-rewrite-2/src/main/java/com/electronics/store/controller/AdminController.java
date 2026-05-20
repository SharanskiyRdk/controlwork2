package com.electronics.store.controller;

import com.electronics.store.model.*;
import com.electronics.store.service.impl.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // Дашборд
    @GetMapping
    public String dashboard() {
        return "admin-dashboard";
    }

    // === Управление категориями ===
    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", adminService.getAllCategories());
        return "admin-categories-list";
    }

    @GetMapping("/categories/create")
    public String createCategoryForm(Model model) {
        model.addAttribute("category", new CategoryEntity());
        return "admin-categories-form";
    }

    @GetMapping("/categories/edit/{id}")
    public String editCategoryForm(@PathVariable Long id, Model model) {
        CategoryEntity category = adminService.getCategoryById(id)
                .orElseThrow(() -> new RuntimeException("Категория не найдена"));
        model.addAttribute("category", category);
        return "admin-categories-form";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@Valid @ModelAttribute("category") CategoryEntity category,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            return "admin-categories-form";
        }
        if (!isSlugUniqueForCategory(category)) {
            bindingResult.rejectValue("slug", "error.category", "Категория с таким slug уже существует");
            return "admin-categories-form";
        }
        adminService.saveCategory(category);
        ra.addFlashAttribute("success", "Категория сохранена");
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        try {
            adminService.deleteCategory(id);
            ra.addFlashAttribute("success", "Категория удалена");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Нельзя удалить категорию, у которой есть товары или атрибуты");
        }
        return "redirect:/admin/categories";
    }

    // === Управление товарами ===
    @GetMapping("/products")
    public String listProducts(Model model) {
        model.addAttribute("products", adminService.getAllProducts());
        return "admin-products-list";
    }

    @GetMapping("/products/create")
    public String createProductForm(Model model) {
        model.addAttribute("product", new ProductEntity());
        model.addAttribute("categories", adminService.getAllCategories());
        model.addAttribute("allAttributeTypes", adminService.getAllAttributeTypes());
        return "admin-products-form";
    }

    @GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model) {
        ProductEntity product = adminService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));
        model.addAttribute("product", product);
        model.addAttribute("categories", adminService.getAllCategories());
        model.addAttribute("allAttributeTypes", adminService.getAllAttributeTypes());
        // группируем существующие значения по типам
        model.addAttribute("existingValues", product.getAttributeValues());
        return "admin-products-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@Valid @ModelAttribute("product") ProductEntity product,
                              BindingResult bindingResult,
                              @RequestParam(required = false) List<Long> attrTypeIds,
                              @RequestParam(required = false) List<String> attrValues,
                              Model model,
                              RedirectAttributes ra) {
        // Проверка уникальности slug в рамках категории
        if (!isSlugUniqueForProduct(product)) {
            bindingResult.rejectValue("slug", "error.product", "Товар с таким slug уже существует в данной категории");
        }

        if (bindingResult.hasErrors()) {
            // Подгружаем данные для формы
            model.addAttribute("categories", adminService.getAllCategories());
            model.addAttribute("allAttributeTypes", adminService.getAllAttributeTypes());
            if (product.getId() != null) {
                model.addAttribute("existingValues", product.getAttributeValues());
            }
            return "admin-products-form";
        }

        // Сохранение товара и характеристик (как у вас было)
        ProductEntity saved = adminService.saveProduct(product);
        // ... обработка attrTypeIds/attrValues
        return "redirect:/admin/products";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes ra) {
        adminService.deleteProduct(id);
        ra.addFlashAttribute("success", "Товар удалён");
        return "redirect:/admin/products";
    }

    // === Управление типами характеристик ===
    @GetMapping("/attribute-types")
    public String listAttributeTypes(Model model) {
        model.addAttribute("attributeTypes", adminService.getAllAttributeTypes());
        model.addAttribute("categories", adminService.getAllCategories());
        return "admin-attributetypes-list";
    }

    @GetMapping("/attribute-types/create")
    public String createAttributeTypeForm(Model model) {
        model.addAttribute("attributeType", new AttributeTypeEntity());
        model.addAttribute("categories", adminService.getAllCategories());
        return "admin-attributetypes-form";
    }

    @GetMapping("/attribute-types/edit/{id}")
    public String editAttributeTypeForm(@PathVariable Long id, Model model) {
        AttributeTypeEntity attrType = adminService.getAttributeTypeById(id)
                .orElseThrow(() -> new RuntimeException("Тип характеристики не найден"));
        model.addAttribute("attributeType", attrType);
        model.addAttribute("categories", adminService.getAllCategories());
        return "admin-attributetypes-form";
    }

    @PostMapping("/attribute-types/save")
    public String saveAttributeType(@ModelAttribute AttributeTypeEntity attributeType, RedirectAttributes ra) {
        adminService.saveAttributeType(attributeType);
        ra.addFlashAttribute("success", "Тип характеристики сохранён");
        return "redirect:/admin/attribute-types";
    }

    @GetMapping("/attribute-types/delete/{id}")
    public String deleteAttributeType(@PathVariable Long id, RedirectAttributes ra) {
        try {
            adminService.deleteAttributeType(id);
            ra.addFlashAttribute("success", "Тип характеристики удалён");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/attribute-types";
    }

    private boolean isSlugUniqueForCategory(CategoryEntity category) {
        if (category.getSlug() == null) return true;
        return adminService.getAllCategories().stream()
                .noneMatch(c -> c.getSlug().equals(category.getSlug()) && !c.getId().equals(category.getId()));
    }

    private boolean isSlugUniqueForProduct(ProductEntity product) {
        if (product.getSlug() == null || product.getCategory() == null) return true;
        return adminService.getAllProducts().stream()
                .noneMatch(p -> p.getCategory().getId().equals(product.getCategory().getId())
                        && p.getSlug().equals(product.getSlug())
                        && !p.getId().equals(product.getId()));
    }
}