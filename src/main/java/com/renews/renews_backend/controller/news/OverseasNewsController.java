// src/main/java/com/renews/renews_backend/controller/news/OverseasNewsController.java
package com.renews.renews_backend.controller.news;

import com.renews.renews_backend.dto.response.news.NewsSummaryResponseDto;
import com.renews.renews_backend.service.news.OverseasNewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news/overseas")
@RequiredArgsConstructor
@CrossOrigin(
        origins = {"http://localhost:3000", "http://localhost:3001"},
        allowCredentials = "true"
)
public class OverseasNewsController {

    private final OverseasNewsService overseasNewsService;

    @GetMapping
    public List<NewsSummaryResponseDto> getOverseasNews(
            @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        return overseasNewsService.getOverseasNews(limit);
    }
}