package com.rodrigosousa.desafioanotaai.controllers;

import com.rodrigosousa.desafioanotaai.domain.category.Category;
import com.rodrigosousa.desafioanotaai.domain.category.CategoryDTO;
import com.rodrigosousa.desafioanotaai.services.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/categories")
public class CategoryController {

    private CategoryService categoryService;

    private CategoryController(CategoryService categoryService){
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<Category> insert(@RequestBody CategoryDTO categoryData){
        Category newCategory = categoryService.insert(categoryData);
        return ResponseEntity.ok().body(newCategory);
    }
}
