package com.paflow.budget.entity;

/*
 * [폴더] budget/entity : 예산 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 원장 기록의 종류
 *        RESERVE 예약 / SPEND 집행 / RELEASE 해제
 */
public enum TransactionType {
    RESERVE,
    SPEND,
    RELEASE;
}
