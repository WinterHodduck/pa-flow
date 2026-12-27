package com.paflow.approval.entity;

/*
 * [폴더] approval/entity : 결재 - DB 테이블의 한 줄을 자바 객체로 표현한 것
 * [역할] 결재자의 종류: 팀장, 본부장, 재무팀장
 */
public enum ApproverType {
    TEAM_LEAD, DIVISION_HEAD, FINANCE_HEAD
}
