package com.paflow.common.dto;

import java.util.List;

import org.springframework.data.domain.Page;

// <T>: "아직 정하지 않은 타입" 자리 (제네릭)
//   PageResponse<EmployeeResponse>로 쓰면 content는 List<EmployeeResponse>가 되고,
//   나중에 PageResponse<DocumentResponse>로 쓰면 결재 문서 목록에도 그대로 재사용할 수 있습니다.
//   그래서 employee 패키지가 아니라 공용(common) 패키지에 둡니다.
public record PageResponse<T>(
        List<T> content, // 이번 페이지의 데이터 목록
        int page, // 현재 페이지 번호 (0부터)
        int size, // 한 페이지 크기
        long totalElements, // 전체 데이터 개수 (count 쿼리 결과)
        int totalPages, // 전체 페이지 수
        boolean first, // 첫 페이지인가
        boolean last // 마지막 페이지인가
) {
    // static 메서드는 객체 없이 부르기 때문에 클래스의 <T>를 볼 수 없습니다.
    // 그래서 메서드 앞에 자기만의 <T>를 다시 선언합니다. ("이 메서드에서 쓸 타입 자리 T")
    public static <T> PageResponse<T> from(Page<T> page) {
        // new PageResponse<>(...): 오른쪽 <>를 비워 두면 Java가 왼쪽(반환 타입)을 보고 T를 알아서 채움
        // 이것이 다이아몬드 연산자의 특징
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
