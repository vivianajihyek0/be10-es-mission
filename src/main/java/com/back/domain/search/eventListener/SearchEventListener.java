package com.back.domain.search.eventListener;

import com.back.domain.product.event.ProductCreatedEvent;
import com.back.domain.product.event.ProductDeletedEvent;
import com.back.domain.product.event.ProductModifiedEvent;
import com.back.domain.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class SearchEventListener {

    private final SearchService searchService;

    // 상품 등록 시 이벤트를 수신하여 검색용 상품 등록
    @TransactionalEventListener
    public void handle(ProductCreatedEvent event) {
        searchService.save(event.product());
    }

    // 상품 수정 시 이벤트를 수신하여 검색용 상품 수정 메서드 호출
    @TransactionalEventListener
    public void handle(ProductModifiedEvent event) {
        searchService.update(event.product());
    }

    // 상품 삭제 시 이벤트를 수신하여 검색용 상품 삭제 메서드 호출
    @TransactionalEventListener
    public void handle(ProductDeletedEvent event) {
        searchService.delete(event.productId());
    }
}
