package com.renews.renews_backend.service.news;

import com.renews.renews_backend.dto.response.news.NewsSummaryResponseDto;

import java.util.List;

/**
 * 해외 뉴스 관련 비즈니스 로직
 * - 홈 섹션2 “해외” 탭
 * - /overseas-news 페이지 등에서 공통 사용
 */
public interface OverseasNewsService {

    /**
     * 해외 뉴스 리스트 조회
     *
     * @param limit 가져올 개수 (null이면 전체 / 또는 기본값)
     */
    List<NewsSummaryResponseDto> getOverseasNews(int limit);
}