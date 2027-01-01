package com.back.domain.search;

public class SearchProductNotFound extends RuntimeException {
    public SearchProductNotFound(String id) {
        super("Search Product with id " + id + " not found");
    }
}
