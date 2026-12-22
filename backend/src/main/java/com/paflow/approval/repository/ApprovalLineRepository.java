package com.paflow.approval.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.LineStatus;

public interface ApprovalLineRepository extends JpaRepository<ApprovalLine, Integer> {

    List<ApprovalLine> findByDocumentIdOrderByStepNoAsc(Integer documentId);

    // 결재자 = 나 AND 줄 상태 = PENDING 인 줄 + 그 줄의 문서 + 문서의 기안자를 SELECT 한 번에
    // join fetch가 없으면 줄마다 문서 SELECT, 기안자 SELECT가 따로 나감 (N+1)
    // 오래 기다린 문서(먼저 상신된 것)가 위로: submittedAt 오름차순
    @Query("select l from ApprovalLine l "
            + "join fetch l.document d "
            + "join fetch d.drafter "
            + "where l.approver.id = :approverId and l.status = :status "
            + "order by d.submittedAt asc")
    List<ApprovalLine> findPendingByApproverId(@Param("approverId") Integer approverId,
            @Param("status") LineStatus status);
}
