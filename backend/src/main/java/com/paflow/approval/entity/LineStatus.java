package com.paflow.approval.entity;

public enum LineStatus {
    WAITING,
    PENDING,
    APPROVED,
    REJECTED,
    SKIPPED; // 반려 혹은 회수로 처리할 필요가 없어짐, 가령 1차 라인이 반려하면 2차라인에 들어가는 내용
}
