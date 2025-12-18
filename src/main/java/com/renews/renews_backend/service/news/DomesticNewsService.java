// src/main/java/com/renews/renews_backend/service/news/DomesticNewsService.java
package com.renews.renews_backend.service.news;

import com.renews.renews_backend.dto.response.news.NewsSummaryResponseDto;
import java.util.List;

public interface DomesticNewsService {

    // 섹션2에서 호출할 메서드
    List<NewsSummaryResponseDto> getDomesticNews(int limit); // limit = 카테고리당 개수
}