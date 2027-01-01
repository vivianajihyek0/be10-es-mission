package com.back.domain.product.service;

import com.back.domain.product.entity.Product;
import com.back.domain.product.event.ProductCreatedEvent;
import com.back.domain.product.event.ProductDeletedEvent;
import com.back.domain.product.event.ProductModifiedEvent;
import com.back.domain.product.exception.ProductNotFoundException;
import com.back.domain.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ApplicationEventPublisher eventPublisher;
    private final ProductRepository productRepository;

    public long count() {
        return productRepository.count();
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional
    public Product create(String name, String category, String description, int price) {
        Product product = productRepository.save(new Product(name, category, description, price));
        eventPublisher.publishEvent(new ProductCreatedEvent(product));
        return product;
    }

    @Transactional
    public Product update(Long id, String name, String category, String description, int price) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.update(name, category, description, price);
        productRepository.save(product);

        // 상품 수정 이벤트 발행
        eventPublisher.publishEvent(new ProductModifiedEvent(product));

        return product;
    }

    @Transactional
    public void delete(Long id) {
        productRepository.deleteById(id);
        eventPublisher.publishEvent(new ProductDeletedEvent(id));
    }

    @Transactional(readOnly = true)
    public List<Product> search(String keyword) {
        if(!StringUtils.hasText(keyword)) {
            return findAll();
        }
        return productRepository.findByNameContaining(keyword);
    }
}
