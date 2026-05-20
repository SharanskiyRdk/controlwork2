package com.electronics.store.service.impl;

import com.electronics.store.model.*;
import com.electronics.store.repository.CategoryRepository;
import com.electronics.store.repository.ProductRepository;
import com.electronics.store.repository.ProductSpecification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CatalogService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Cacheable(value = "categories", unless = "#result == null")
    public List<CategoryEntity> getAllCategories() {
        log.info("Loading all categories from DB");
        return categoryRepository.findAll();
    }

    @Cacheable(value = "categoryBySlug", key = "#slug", unless = "#result == null")
    public Optional<CategoryEntity> getCategoryBySlug(String slug) {
        log.info("Loading category by slug '{}' from DB", slug);
        return categoryRepository.findBySlug(slug);
    }

    @Transactional(readOnly = true)
    public Page<ProductEntity> getProductsByCategory(String categorySlug, Map<Long, List<String>> filters, Pageable pageable) {
        Specification<ProductEntity> spec = Specification.where(ProductSpecification.byCategorySlug(categorySlug));
        if (filters != null && !filters.isEmpty()) {
            spec = spec.and(ProductSpecification.byAttributeFilters(filters));
        }
        return productRepository.findAll(spec, pageable);
    }

    @Cacheable(value = "availableFilters", key = "#categorySlug", unless = "#result == null")
    public Map<AttributeTypeEntity, List<String>> getAvailableFiltersForCategory(String categorySlug) {
        log.info("Loading available filters for category '{}' from DB", categorySlug);
        // Загружаем категорию с её allowedAttributeTypes
        CategoryEntity category = categoryRepository.findBySlug(categorySlug)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Для каждого типа характеристики получаем список уникальных значений среди товаров этой категории
        Map<AttributeTypeEntity, List<String>> filterOptions = new LinkedHashMap<>();
        for (AttributeTypeEntity attrType : category.getAllowedAttributeTypeEntities()) {
            // Выполняем запрос: SELECT DISTINCT av.value FROM AttributeValue av WHERE av.attributeType = attrType AND av.product.category.slug = categorySlug
            List<String> distinctValues = getDistinctAttributeValuesForType(attrType.getId(), categorySlug);
            if (!distinctValues.isEmpty()) {
                filterOptions.put(attrType, distinctValues);
            }
        }
        return filterOptions;
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctAttributeValuesForType(Long attributeTypeId, String categorySlug) {
        // Можно через @Query в репозитории, но для простоты используем JPQL вручную
        return productRepository.findDistinctAttributeValues(attributeTypeId, categorySlug);
    }
}