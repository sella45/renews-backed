package com.renews.renews_backend.util.news;

import com.renews.renews_backend.dto.response.news.NewsSummaryResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

@Slf4j
@Component
public class DomesticNewsCrawler {

    // 네이버 언론사별 많이 본 뉴스 (섹션별)
    private static final String NAVER_RANKING_URL =
            "https://news.naver.com/main/ranking/popularDay.naver?mid=etc&sid1=%s";

    // 카테고리명 ↔ sid1 매핑
    private static final Map<String, String> SID1_MAP = Map.of(
            "정치", "100",
            "경제", "101",
            "사회", "102",
            "문화", "103",   // 생활/문화
            "IT과학", "105"
            // 스포츠도 추가해야 함 
    );

    /**
     * 오늘의 이슈 전체
     * - 카테고리: 정치 / 경제 / 사회 / 문화 / IT과학
     * - 각 카테고리에서 1개씩 (가능하면 서로 다른 기사)
     */
    public List<NewsSummaryResponseDto> crawlTodayIssues(int perCategoryParam) {

        int perCategoryFixed = 1; // 카테고리당 1개만 사용 (파라미터 무시)

        List<NewsSummaryResponseDto> result = new ArrayList<>();
        Set<String> usedTitles = new HashSet<>(); // 중복 제목 방지용 /* 제목 중복 제거 */

        for (Map.Entry<String, String> entry : SID1_MAP.entrySet()) {
            String categoryName = entry.getKey();
            String sid1 = entry.getValue();

            List<NewsSummaryResponseDto> list =
                    crawlGeneralRankingByCategory(categoryName, sid1, perCategoryFixed, usedTitles);

            result.addAll(list);
        }

        log.info("국내 카테고리별 오늘의 이슈 총 {}건", result.size());
        return result;
    }

    /**
     * 네이버 섹션별 많이 본 뉴스 크롤링
     * - sid1 : 100(정치),101(경제),102(사회),103(생활/문화),105(IT/과학)
     * - usedTitles 로 다른 카테고리와 중복되는 제목은 건너뛴다.
     */
    private List<NewsSummaryResponseDto> crawlGeneralRankingByCategory(
            String categoryName,
            String sid1,
            int perCategory,
            Set<String> usedTitles
    ) {
        List<NewsSummaryResponseDto> list = new ArrayList<>();
        String url = String.format(NAVER_RANKING_URL, sid1);

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")  // UA 설정 /* 봇 차단 회피용 */
                    .timeout(5000)
                    .get();

            // 언론사별 랭킹 박스 안의 리스트만 선택
            Elements items = doc.select("div.rankingnews_box ul.rankingnews_list > li");
            log.debug("[{}] items size = {}", categoryName, items.size());

            int count = 0;
            for (Element li : items) {
                if (count >= perCategory) break;

                // 제목
                Element titleEl = li.selectFirst("a.list_title");
                if (titleEl == null) continue;

                String title = titleEl.text().trim();
                if (title.isBlank()) continue;

                // 다른 카테고리에서 이미 사용한 제목이면 스킵
                if (usedTitles.contains(title)) {
                    continue; // 중복 기사 /* 제목 중복이면 패스 */
                }

                // 시간 텍스트 (예: "7시간전", "32분전")
                Element timeEl = li.selectFirst("span.list_time");
                String timeText = timeEl != null ? timeEl.text().trim() : "";
                int minutesAgo = parseMinutesAgo(timeText); // "7시간전" → 420분 등 /* 분 단위로 변경 */

                // 썸네일 이미지
String thumbnailUrl = null;
Element imgEl = li.selectFirst("a.list_img img"); // 기존에 썸네일 뽑던 코드

if (imgEl != null) {
    thumbnailUrl = imgEl.absUrl("src"); // 원본 썸네일 URL

    // 70x70 짜리면 더 큰 사이즈로 교체
    if (thumbnailUrl.contains("type=nf70_70")) {
        // 필요하면 nf160_106, nf240_160 등으로 바꿔봐도 됨
        thumbnailUrl = thumbnailUrl.replace("type=nf70_70", "type=nf240_160");
    }
}

                // 언론사 (있으면)
                Element pressEl = li.selectFirst(".rankingnews_press, .list_press, .press");
                String press = pressEl != null ? pressEl.text().trim() : "";

                NewsSummaryResponseDto dto = NewsSummaryResponseDto.builder()
                        .id(null)                      // DB 미저장 /* 아직 저장 안 함 */
                        .category(categoryName)        // 우리 쪽 카테고리명
                        .title(title)
                        .summary(title)                // 요약 없으니까 일단 제목 /* 임시 요약 */
                        .source(press)                 // 언론사 (없으면 빈 문자열)
                        .minutesAgo(minutesAgo)        // N분 전 기준
                        .thumbnailUrl(thumbnailUrl)    // 썸네일 URL
                        // .url(link) 
                        .bookmarked(false)
                        .build();

                list.add(dto);
                usedTitles.add(title); // 전역 Set에 추가 /* 제목 사용 기록 */
                count++;
            }

            log.info("네이버 {} 랭킹 뉴스 {}건 크롤링 성공 (sid1={}, url={})",
                    categoryName, list.size(), sid1, url);

        } catch (IOException e) {
            log.error("네이버 {} 랭킹 크롤링 실패 (sid1={}, url={})",
                    categoryName, sid1, url, e);
        }

        return list;
    }

    /**
     * "7시간전", "32분전" 같은 문자열을 분 단위 숫자로 변환
     * - "7시간전"  → 420
     * - "32분전"   → 32
     * - 형식이 예상과 다르면 기본 60분
     */
    private int parseMinutesAgo(String text) {
        if (text == null || text.isBlank()) return 60; // 기본 1시간 /* 기본값 */

        try {
            // 숫자만 추출
            String digits = text.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) return 60;

            int value = Integer.parseInt(digits);

            if (text.contains("시간")) {
                return value * 60; // 시간 → 분 /* 시간 단위 */
            } else if (text.contains("분")) {
                return value;      // 그대로 분 /* 분 단위 */
            } else {
                return 60;         // 기타 형식은 일단 60분 /* fallback */
            }
        } catch (Exception e) {
            log.warn("시간 파싱 실패: '{}'", text, e);
            return 60;
        }
    }
}