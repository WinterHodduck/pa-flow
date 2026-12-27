package com.paflow.approval;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.paflow.approval.entity.DocumentStatus;

class DocumentStatusTest {

    @Test
    @DisplayName("작성 중 문서는 상신할 수 있다") // 결과 화면에 보일 이름
    void draftCanMoveToPending() {
        // assertThat(실제 값).기대() : 다르면 테스트 실패
        assertThat(DocumentStatus.DRAFT.canMoveTo(DocumentStatus.PENDING)).isTrue();
    }

    @Test
    @DisplayName("작성 중 문서는 바로 승인할 수 없다")
    void draftCanMoveToApproved() {
        assertThat(DocumentStatus.DRAFT.canMoveTo(DocumentStatus.APPROVED)).isFalse();
    }

    @Test
    @DisplayName("승인된 문서는 회수할 수 없다")
    void draftCanMoveToCanceled() {
        assertThat(DocumentStatus.APPROVED.canMoveTo(DocumentStatus.CANCELED)).isFalse();
    }
}
