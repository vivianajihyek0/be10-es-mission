package com.back.domain.search;

import com.back.domain.product.entity.Product;
import com.back.domain.product.event.ProductDeletedEvent;
import com.back.domain.product.event.ProductModifiedEvent;
import com.back.domain.search.document.SearchProduct;
import com.back.domain.search.eventListener.SearchEventListener;
import com.back.domain.search.repository.SearchProductRepository;
import com.back.domain.search.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SearchEventListenerTest {
    @Mock
    private SearchProductRepository searchProductRepository;
    @InjectMocks
    private SearchService searchService;
    private SearchEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new SearchEventListener(searchService);
    }

    @Test
    @DisplayName("수정 이벤트를 받으면 같은 문서 ID에 변경된 이름과 자동완성 이름, 카테고리를 저장한다")
    void handle_savesUpdatedSearchProductWithOriginalId() {
        // given
        var product = new Product("연필", "문구", "기존 상품", 500);
        ReflectionTestUtils.setField(product, "id", 42L);
        product.update("무선 마우스", "전자기기", "변경 상품", 15000);

        // when
        listener.handle(new ProductModifiedEvent(product));

        // then
        var captor = ArgumentCaptor.forClass(SearchProduct.class);
        verify(searchProductRepository).save(captor.capture());
        var document = captor.getValue();
        assertThat(document.getId()).isEqualTo("42");
        assertThat(document.getName()).isEqualTo("무선 마우스");
        assertThat(document.getAutoName()).isEqualTo("무선 마우스");
        assertThat(document.getCategory()).isEqualTo("전자기기");
    }

    @Test
    @DisplayName("삭제 이벤트를 받으면 상품 ID를 문자열로 변환해 해당 검색 문서를 삭제한다")
    void handle_deletesSearchProductByDocumentId() {
        // given
        var event = new ProductDeletedEvent(42L);

        // when
        listener.handle(event);

        // then
        verify(searchProductRepository).deleteById("42");
    }
}
