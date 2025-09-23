package com.rodrigosousa.desafioanotaai.services;

import com.rodrigosousa.desafioanotaai.domain.category.Category;
import com.rodrigosousa.desafioanotaai.domain.category.exceptions.CategoryNotFoundException;
import com.rodrigosousa.desafioanotaai.domain.product.Product;
import com.rodrigosousa.desafioanotaai.domain.product.ProductDTO;
import com.rodrigosousa.desafioanotaai.domain.product.exceptions.ProductNotFoundException;
import com.rodrigosousa.desafioanotaai.repositories.ProductRepository;
import com.rodrigosousa.desafioanotaai.services.aws.AwsSnsService;
import com.rodrigosousa.desafioanotaai.services.aws.MessageDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final CategoryService categoryService;

    private final ProductRepository productRepository;

    private final AwsSnsService snsService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService, AwsSnsService snsService) {
        this.snsService = snsService;
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public Product insert(ProductDTO productData) {
        Category category = categoryService.getById(productData.categoryId())
                                    .orElseThrow(CategoryNotFoundException::new);

        Product newProduct = new Product(productData);

        productRepository.save(newProduct);
        this.snsService.publish(new MessageDTO(newProduct.toString()));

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
                    .orElseThrow(CategoryNotFoundException::new);
            product.setCategory(productData.categoryId());
        }

        if(!productData.title().isEmpty()) product.setTitle(productData.title());
        if(!productData.description().isEmpty()) product.setDescription(productData.description());
        if(productData.price() != null) product.setPrice(productData.price());

        productRepository.save(product);
        this.snsService.publish(new MessageDTO(product.toString()));

        return product;
    }

    public void delete(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(ProductNotFoundException::new);

        productRepository.delete(product);
    }
}
