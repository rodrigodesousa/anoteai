package com.rodrigosousa.desafioanotaai.services;

import com.rodrigosousa.desafioanotaai.domain.category.Category;
import com.rodrigosousa.desafioanotaai.domain.category.CategoryDTO;
import com.rodrigosousa.desafioanotaai.domain.category.exceptions.CategoryNotFoundException;
import com.rodrigosousa.desafioanotaai.repositories.CategoryRepository;
import com.rodrigosousa.desafioanotaai.services.aws.AwsSnsService;
import com.rodrigosousa.desafioanotaai.services.aws.MessageDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private CategoryRepository categoryRepository;

    private final AwsSnsService snsService;

    public CategoryService(CategoryRepository categoryRepository, AwsSnsService snsService) {
        this.snsService = snsService;
        this.categoryRepository = categoryRepository;
    }

    public Category insert(CategoryDTO categoryData) {
        Category newCategory = new Category(categoryData);

        categoryRepository.save(newCategory);
        this.snsService.publish(new MessageDTO(newCategory.toString()));

        return newCategory;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category update(String id, CategoryDTO categoryData) {
        Category category = categoryRepository.findById(id)
                                .orElseThrow(CategoryNotFoundException::new);

        if(!categoryData.title().isEmpty()) category.setTitle(categoryData.title());
        if(!categoryData.description().isEmpty()) category.setDescription(categoryData.description());

        categoryRepository.save(category);
        this.snsService.publish(new MessageDTO(category.toString()));

        return  category;
    }

    public void delete(String id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(CategoryNotFoundException::new);

        categoryRepository.delete(category);
    }

    public Optional<Category> getById(String id) {
        return categoryRepository.findById(id);
    }
}
