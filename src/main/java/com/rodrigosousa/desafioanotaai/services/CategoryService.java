package com.rodrigosousa.desafioanotaai.services;

import com.rodrigosousa.desafioanotaai.domain.category.Category;
import com.rodrigosousa.desafioanotaai.domain.category.CategoryDTO;
import com.rodrigosousa.desafioanotaai.repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category insert(CategoryDTO categoryData) {
        Category newCategory = new Category(categoryData);

        return categoryRepository.save(newCategory);
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }
}
