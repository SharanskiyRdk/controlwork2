package com.electronics.store.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueSlugValidator.class)
@Documented
public @interface UniqueSlug {
    String message() default "Товар с таким slug уже существует в данной категории";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}