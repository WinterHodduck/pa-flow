package com.paflow.approval;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.paflow.approval.entity.DocumentStatus;

/*
 * [폴더] test/approval : 결재 코드를 확인하는 테스트
 * [역할] 문서 상태 규칙(canMoveTo)이 맞는지 확인. DB 없이 빠르게 실행됨
 */
class DocumentStatusTest {

    // [역할] DRAFT → PENDING은 되는지 확인
    @Test
    @DisplayName("작성 중 문서는 상신할 수 있다") // 결과 화면에 보일 이름
    void draftCanMoveToPending() {
        // assertThat(실제 값).기대() : 다르면 테스트 실패
        assertThat(DocumentStatus.DRAFT.canMoveTo(DocumentStatus.PENDING)).isTrue();
    }

    // [역할] DRAFT → APPROVED는 안 되는지 확인
    @Test
    @DisplayName("작성 중 문서는 바로 승인할 수 없다")
    void draftCanMoveToApproved() {
        assertThat(DocumentStatus.DRAFT.canMoveTo(DocumentStatus.APPROVED)).isFalse();
    }

    // [역할] APPROVED → CANCELED는 안 되는지 확인
    @Test
    @DisplayName("승인된 문서는 회수할 수 없다")
    void draftCanMoveToCanceled() {
        assertThat(DocumentStatus.APPROVED.canMoveTo(DocumentStatus.CANCELED)).isFalse();
    }
}
