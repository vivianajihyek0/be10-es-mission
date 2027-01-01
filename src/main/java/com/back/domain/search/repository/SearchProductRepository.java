package com.back.domain.search.repository;

import com.back.domain.search.document.SearchProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SearchProductRepository extends ElasticsearchRepository<SearchProduct, String> {
    Page<SearchProduct> findByCategory(String category, Pageable pageable);

    Page<SearchProduct> findByName(String keyword, Pageable pageable);

    Page<SearchProduct> findByNameAndCategory(String keyword, String category, Pageable pageable);

    Page<SearchProduct> findByAutoName(String keyword, Pageable pageable);

    @Query("""
            {
              "match": {
                "name": {
                  "query": "?0",
                  "fuzziness": "AUTO"
                }
              }
            }
            """)
    Page<SearchProduct> findByNameFuzzy(String keyword, Pageable pageable);

    @Query("""
            {
              "bool": {
                "must": {
                  "match": {
                    "name": {
                      "query": "?0",
                      "fuzziness": "AUTO"
                    }
                  }
                },
                "filter": {
                  "term": {
                    "category": "?1"
                  }
                }
              }
            }
            """)
    Page<SearchProduct> findByNameFuzzyAndCategory(String keyword, String category, Pageable pageable);
}
