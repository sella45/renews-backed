package com.renews.renews_backend.service.news.impl;

import com.renews.renews_backend.dto.response.news.NewsSummaryResponseDto;
import com.renews.renews_backend.service.news.OverseasNewsService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OverseasNewsServiceImpl implements OverseasNewsService {

    @Override
    public List<NewsSummaryResponseDto> getOverseasNews(int limit) {
        // ★ 더미 데이터
        List<NewsSummaryResponseDto> list = new ArrayList<>();

        list.add(NewsSummaryResponseDto.builder()
                .id(101L)
                .category("세계")
                .title("미국 주요국 성장률 둔화…글로벌 경기 반등 변수")
                .summary("세계 주요국 성장률이 둔화되면서 국제 시장 변동성이 커지고 있습니다.")
                .source("BBC")
                .minutesAgo(29)
                .bookmarked(false)
                .build());

        list.add(NewsSummaryResponseDto.builder()
                .id(102L)
                .category("사회")
                .title("유럽 기후 회의에서 탄소 감축 목표 조정 논의")
                .summary("탄소 배출 감축 목표를 재조정하기 위한 국제 논의가 진행되고 있습니다.")
                .source("CNN")
                .minutesAgo(36)
                .bookmarked(false)
                .build());

        if (limit > 0 && list.size() > limit) {
            return list.subList(0, limit);
        }
        return list;
    }
}