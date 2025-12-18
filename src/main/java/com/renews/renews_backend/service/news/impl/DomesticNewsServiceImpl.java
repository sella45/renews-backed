// src/main/java/com/renews/renews_backend/service/news/impl/DomesticNewsServiceImpl.java
package com.renews.renews_backend.service.news.impl;

import com.renews.renews_backend.dto.response.news.NewsSummaryResponseDto;
import com.renews.renews_backend.service.news.DomesticNewsService;
import com.renews.renews_backend.util.news.DomesticNewsCrawler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DomesticNewsServiceImpl implements DomesticNewsService {

    private final DomesticNewsCrawler domesticNewsCrawler; // 크롤러 주입

    @Override
    public List<NewsSummaryResponseDto> getDomesticNews(int limit) {
        // limit = 카테고리당 가져올 개수(섹션2에서는 5로 요청 중)
        int perCategory = Math.max(limit, 1); // 최소 1개 /* 카테고리당 최소 1개 보장 */

        // 네이버 랭킹 페이지에서 카테고리별로 모아서 가져오기
        return domesticNewsCrawler.crawlTodayIssues(perCategory); /* 크롤링 호출 */
    }
}