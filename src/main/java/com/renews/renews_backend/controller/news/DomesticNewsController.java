// src/main/java/com/renews/renews_backend/controller/news/DomesticNewsController.java
package com.renews.renews_backend.controller.news;

import com.renews.renews_backend.dto.response.news.NewsSummaryResponseDto;
import com.renews.renews_backend.service.news.DomesticNewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class DomesticNewsController {

    private final DomesticNewsService domesticNewsService;

    @GetMapping("/domestic")
    public List<NewsSummaryResponseDto> getDomesticNews(
            @RequestParam(name = "limit", defaultValue = "5") int limit
    ) {
        return domesticNewsService.getDomesticNews(limit);
    }
}