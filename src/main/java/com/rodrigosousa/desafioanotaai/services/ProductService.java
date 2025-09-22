package com.rodrigosousa.desafioanotaai.services;

import com.rodrigosousa.desafioanotaai.domain.category.Category;
import com.rodrigosousa.desafioanotaai.domain.category.exceptions.CategoryNotFoundException;
import com.rodrigosousa.desafioanotaai.domain.product.Product;
import com.rodrigosousa.desafioanotaai.domain.product.ProductDTO;
import com.rodrigosousa.desafioanotaai.domain.product.exceptions.ProductNotFoundException;
import com.rodrigosousa.desafioanotaai.repositories.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private CategoryService categoryService;

    private ProductRepository productRepository;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public Product insert(ProductDTO productData) {
        Category category = categoryService.getById(productData.categoryId())
                                    .orElseThrow(CategoryNotFoundException::new);

        Product newProduct = new Product(productData);
        newProduct.setCategory(category);
        productRepository.save(newProduct);

        return newProduct;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product update(String id, ProductDTO productData) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);

        if(productData.categoryId() != null){
            categoryService.getById(productData.categoryId())
                    .ifPresent(product::setCategory);
        }

        if(!productData.title().isEmpty()) product.setTitle(productData.title());
        if(!productData.description().isEmpty()) product.setDescription(productData.description());
        if(productData.price() != null) product.setPrice(productData.price());

        productRepository.save(product);
        return product;
    }

    public void delete(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);

        productRepository.delete(product);
    }
}
