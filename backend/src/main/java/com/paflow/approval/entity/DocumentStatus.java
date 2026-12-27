package com.paflow.approval.entity;

/*
 * [폴더] approval/entity : 결재 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 문서의 상태 다섯 가지와, 어느 상태로 갈 수 있는지 정한 규칙
 *        DRAFT 작성 중 / PENDING 결재 중 / APPROVED 승인 / REJECTED 반려 / CANCELED 회수
 */
public enum DocumentStatus {

    DRAFT,
    PENDING,
    APPROVED,
    REJECTED,
    CANCELED;

    // [역할] 지금 상태에서 next 상태로 가도 되는지 알려 줌
    public boolean canMoveTo(DocumentStatus next) {
        return switch (this) {
            case DRAFT -> next == PENDING;
            case PENDING -> next == APPROVED || next == REJECTED || next == CANCELED;
            case APPROVED, REJECTED, CANCELED -> false;
        };

    }
}
