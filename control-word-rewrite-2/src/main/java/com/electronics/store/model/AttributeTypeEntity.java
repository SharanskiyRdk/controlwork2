package com.electronics.store.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "attribute_type")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttributeTypeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название характеристики не может быть пустым")
    @Size(max = 50, message = "Название характеристики не более 50 символов")
    private String name;

    @NotNull(message = "Категория обязательна")
    @ManyToOne
    @JoinColumn(name = "category_id")
    private CategoryEntity category;
}