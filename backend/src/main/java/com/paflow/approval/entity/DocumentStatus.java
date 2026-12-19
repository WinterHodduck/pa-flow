package com.paflow.approval.entity;

// 결재 문서의 상태
public enum DocumentStatus {

    DRAFT, // 작성 중: 상신 전, 결재선 없음
    PENDING, // 결재 진행 중
    APPROVED, // 최종 승인
    REJECTED, // 반려
    CANCELED; // 기안자가 회수
    // ↑ 상수 뒤에 메서드가 오면 마지막 상수 뒤에 세미콜론 필수

    // "지금 상태(this)에서 next로 갈 수 있나?"를 enum 자신이 대답 = 상태 머신
    // 규칙이 여기 한 곳에만 있어서 승인·반려·회수 코드에 if문이 흩어지지 않음
    public boolean canMoveTo(DocumentStatus next) {
        return switch (this) {
            case DRAFT -> next == PENDING; // 작성중 -> 상신
            case PENDING -> next == APPROVED || next == REJECTED || next == CANCELED;
            case APPROVED, REJECTED, CANCELED -> false; // 끝난 문서는 어디로도 가지 못함
        }; // switch "식" 이라 세미클론 추가
           // default 없음: 상태를 추가하고 여기를 안 고치면 컴파일 오류로 알려줌
    }
}
