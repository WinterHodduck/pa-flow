package com.paflow.approval.entity;

/*
 * [폴더] approval/entity : 결재 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 결재선 한 줄의 상태
 *        WAITING 아직 차례 아님 / PENDING 지금 차례 / APPROVED 승인 / REJECTED 반려 / SKIPPED 생략
 */
public enum LineStatus {
    WAITING,
    PENDING,
    APPROVED,
    REJECTED,
    SKIPPED;
}
