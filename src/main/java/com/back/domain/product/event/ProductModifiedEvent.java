package com.back.domain.product.event;

import com.back.domain.product.entity.Product;

// 상품 수정 이벤트
public record ProductModifiedEvent(Product product) {
}
