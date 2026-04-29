package com.zerovault.controller;

import com.zerovault.dto.SearchResultResponse;
import com.zerovault.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public ResponseEntity<List<SearchResultResponse>> search(
        @RequestParam String query,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(searchService.search(query, userDetails.getUsername()));
    }
}
