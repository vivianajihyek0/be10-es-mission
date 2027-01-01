package com.back.domain.search;

import com.back.domain.product.repository.ProductRepository;
import com.back.domain.product.service.ProductService;
import com.back.domain.search.repository.SearchProductRepository;
import com.back.domain.search.service.SearchService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

// 커밋 후 실행되는 리스너를 확인하기 위해 테스트 전체를 트랜잭션으로 감싸지 않는다.
@SpringBootTest
class ProductSearchSyncIntegrationTest {
    @Autowired
    private ProductService productService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private SearchProductRepository searchProductRepository;
    @Autowired
    private SearchService searchService;

    private Long productId;
    private String documentId;

    @BeforeEach
    void createIndexedProduct() {
        productId = productService.create("LunarPencil", "문구", "연필", 500).getId();
        documentId = productId.toString();
        var original = searchProductRepository.findById(documentId).orElseThrow();
        assertThat(original.getName()).isEqualTo("LunarPencil");
        assertThat(searchService.autoComplete("Lunar")).containsExactly("LunarPencil");
    }

    @AfterEach
    void cleanUpProduct() {
        if (productId != null && productRepository.existsById(productId)) {
            productService.delete(productId);
        }
    }

    @Test
    @DisplayName("상품을 수정하면 기존 검색 문서와 자동완성 후보가 새 상품 정보로 바뀐다")
    void update_replacesSearchDocumentAndSuggestions() {
        // given
        long countBefore = searchProductRepository.count();

        // when
        productService.update(productId, "SolarSpeaker", "전자기기", "스피커", 15000);

        // then
        var product = productRepository.findById(productId).orElseThrow();
        assertThat(product.getName()).isEqualTo("SolarSpeaker");
        assertThat(product.getCategory()).isEqualTo("전자기기");

        var document = searchProductRepository.findById(documentId).orElseThrow();
        assertThat(document.getName()).isEqualTo(product.getName());
        assertThat(document.getAutoName()).isEqualTo(product.getName());
        assertThat(document.getCategory()).isEqualTo(product.getCategory());
        assertThat(searchProductRepository.count()).isEqualTo(countBefore);
        assertThat(searchService.autoComplete("Lunar")).isEmpty();
        assertThat(searchService.autoComplete("Solar")).containsExactly("SolarSpeaker");
    }

    @Test
    @DisplayName("상품을 삭제하면 DB 상품과 해당 검색 문서, 자동완성 후보가 사라진다")
    void delete_removesSearchDocumentAndSuggestions() {
        // given
        long countBefore = searchProductRepository.count();

        // when
        productService.delete(productId);

        // then
        assertThat(productRepository.findById(productId)).isEmpty();
        assertThat(searchProductRepository.findById(documentId)).isEmpty();
        assertThat(searchProductRepository.count()).isEqualTo(countBefore - 1);
        assertThat(searchService.autoComplete("Lunar")).isEmpty();
    }
}
