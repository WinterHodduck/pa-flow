package com.paflow.common.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/*
 * [폴더] common/dto : 여러 기능이 함께 쓰는 응답 모양
 * [역할] 목록을 페이지로 나눠 보낼 때 쓰는 공통 모양: 내용, 지금 페이지, 전체 개수 등
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {

    // [역할] 스프링의 Page를 우리가 정한 모양으로 바꿈
    public static <T> PageResponse<T> from(Page<T> page) {

        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast());
    }
}
