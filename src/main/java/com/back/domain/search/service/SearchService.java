package com.back.domain.search.service;

import com.back.domain.product.entity.Product;
import com.back.domain.product.repository.ProductRepository;
import com.back.domain.search.SearchProductNotFound;
import com.back.domain.search.document.SearchProduct;
import com.back.domain.search.repository.SearchProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final ProductRepository productRepository;
    private final SearchProductRepository searchProductRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    // 상품 검색
    public Page<SearchProduct> search(String keyword, String category, Pageable pageable) {
        // 검색어가 없는 경우 전체 검색 
        if(!StringUtils.hasText(keyword)) {
            return findAll(category, pageable);
        }

        // 검색어가 있는 경우 필터 검색
        Page<SearchProduct> result = findByNameAndCategory(keyword, category, pageable);

        // 검색 결과가 0인 경우 오타를 보정한 검색결과를 반환
        if (result.getTotalElements() == 0) {
            return findByNameAndCategoryFuzzy(keyword, category, pageable);
        }

        return result;
    }

    // 엘라스틱 서치) 검색어 오타 보정하여 검색
    private Page<SearchProduct> findByNameAndCategoryFuzzy(String keyword, String category, Pageable pageable) {
        return StringUtils.hasText(category) 
            ? searchProductRepository.findByNameFuzzyAndCategory(keyword, category, pageable)
            : searchProductRepository.findByNameFuzzy(keyword, pageable);
    }

    // 엘라스틱 서치) 검색어와 카테고리로 검색
    private Page<SearchProduct> findByNameAndCategory(String keyword, String category, Pageable pageable) {
        return StringUtils.hasText(category) 
        ? searchProductRepository.findByNameAndCategory(keyword, category, pageable) 
        : searchProductRepository.findByName(keyword, pageable);
    }

    //엘라스틱 서치) 카테고리로 검색 
    private Page<SearchProduct> findAll(String category, Pageable pageable) {
        return StringUtils.hasText(category) 
        ? searchProductRepository.findByCategory(category, pageable)
        : searchProductRepository.findAll(pageable);
    }

    // 자동완성
    public List<String> autoComplete(String keyword) {
        return searchProductRepository.findByAutoName(keyword, PageRequest.of(0, 5))
                .map(SearchProduct::getName)
                .getContent();
    }

    // 검색용 사본을 비우고, 상품을 모두 다시 옮긴다 (연습용)
    public void syncAll() {
        IndexOperations indexOps = elasticsearchOperations.indexOps(SearchProduct.class);
        indexOps.delete();
        indexOps.createWithMapping();

        List<SearchProduct> products = productRepository.findAll()
                .stream()
                .map(SearchProduct::from)
                .toList();
        searchProductRepository.saveAll(products);

        log.debug("검색용 상품 {}건 저장", products.size());
    }

    // 상품 저장
    public void save(Product product) {
        searchProductRepository.save(SearchProduct.from(product));
    }

    // 상품 수정
    public SearchProduct update(Product product) {
        SearchProduct searchProduct = searchProductRepository.findById(Long.toString(product.getId()))
                .orElseThrow(() -> new SearchProductNotFound(Long.toString(product.getId())));
        searchProduct.update(product.getName(), product.getCategory());
        return searchProductRepository.save(searchProduct);
    }

    // 상품 삭제
    public void delete(Long id) {
        searchProductRepository.deleteById(Long.toString(id));
    }



}
