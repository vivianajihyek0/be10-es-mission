package com.back.domain.product;

import com.back.domain.product.entity.Product;
import com.back.domain.product.event.ProductDeletedEvent;
import com.back.domain.product.event.ProductModifiedEvent;
import com.back.domain.product.exception.ProductNotFoundException;
import com.back.domain.product.repository.ProductRepository;
import com.back.domain.product.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("수정한 상품을 담아 상품 수정 이벤트를 발행한다")
    void update_publishesModifiedProduct() {
        // given
        var product = new Product("연필", "문구", "기존 상품", 500);
        when(productRepository.findById(42L)).thenReturn(Optional.of(product));

        // when
        productService.update(42L, "무선 마우스", "전자기기", "변경 상품", 15000);

        // then
        assertThat(product.getName()).isEqualTo("무선 마우스");
        assertThat(product.getCategory()).isEqualTo("전자기기");
        verify(eventPublisher).publishEvent(new ProductModifiedEvent(product));
    }

    @Test
    @DisplayName("없는 상품을 수정하면 예외가 발생하고 검색에 전달할 이벤트를 발행하지 않는다")
    void update_rejectsMissingProductWithoutPublishingEvent() {
        // given
        when(productRepository.findById(42L)).thenReturn(Optional.empty());

        // when
        var error = catchThrowable(() -> productService.update(42L, "연필", "문구", "변경 상품", 500));

        // then
        assertThat(error).isInstanceOf(ProductNotFoundException.class).hasMessageContaining("42");
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("삭제한 상품의 ID로 상품 삭제 이벤트를 발행한다")
    void delete_publishesDeletedProductId() {
        // given
        Long id = 42L;

        // when
        productService.delete(id);

        // then
        verify(productRepository).deleteById(id);
        verify(eventPublisher).publishEvent(new ProductDeletedEvent(id));
    }
}
