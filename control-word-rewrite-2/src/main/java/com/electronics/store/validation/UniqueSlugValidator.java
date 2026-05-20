package com.electronics.store.validation;

import com.electronics.store.model.ProductEntity;
import com.electronics.store.repository.ProductRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniqueSlugValidator implements ConstraintValidator<UniqueSlug, ProductEntity> {

    private final ProductRepository productRepository;

    @Override
    public boolean isValid(ProductEntity product, ConstraintValidatorContext context) {
        if (product == null || product.getSlug() == null || product.getCategory() == null) {
            return true;
        }
        return !productRepository.existsBySlugAndCategoryIdAndIdNot(
                product.getSlug(),
                product.getCategory().getId(),
                product.getId() != null ? product.getId() : 0L
        );
    }
}