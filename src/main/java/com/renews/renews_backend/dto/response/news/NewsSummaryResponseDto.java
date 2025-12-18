package com.renews.renews_backend.dto.response.news;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 홈 섹션2 / 국내·해외 뉴스 리스트 / 마이페이지 북마크 리스트에서
 * 공통으로 사용하는 “뉴스 요약 정보” DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsSummaryResponseDto {

    private Long id;           // 뉴스 PK (향후 DB 기준)
    private String category;   // 정치 / 경제 / 사회 / 문화 / 스포츠 / IT과학 등
    private String title;      // 제목
    private String summary;    // 한 줄 요약 (섹션2 카드 내용)
    private String source;     // 언론사
    private int minutesAgo;    // N분 전 (더미 기준, 나중에 시간 계산으로 변경 가능)

    private String thumbnailUrl; // 썸네일 URL (없으면 null)
    private String url;
    
    private boolean bookmarked; // 현재 로그인 유저 기준 북마크 여부 (섹션2에서는 일단 false 고정)
}