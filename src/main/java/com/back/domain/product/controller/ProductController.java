package com.back.domain.product.controller;

import com.back.domain.product.entity.Product;
import com.back.domain.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    record CreateProductRequest(
            @NotBlank String name,
            @NotBlank String category,
            String description,
            @Positive int price
    ) {
    }

    record UpdateProductRequest(
            Long id,
            @NotBlank String name,
            @NotBlank String category,
            String description,
            @Positive int price
    ) {

    }


    @GetMapping(params = "keyword")
    public List<Product> search(@RequestParam(defaultValue = "") String keyword) {
        return productService.search(keyword);
    }

    @GetMapping
    public List<Product> findAll() {
        return productService.findAll();
    }

    @PostMapping
    public Product create(@RequestBody @Valid CreateProductRequest request) {
        return productService.create(
                request.name(), request.category(), request.description(), request.price()
        );
    }

    @PatchMapping
    public Product update(@RequestBody @Valid UpdateProductRequest request) {
        return productService.update(
                request.id,
                request.name,
                request.category(),
                request.description(),
                request.price()
        );
    }
    @DeleteMapping
    public void delete(@RequestBody Long id) {
        productService.delete(id);
    }
}
