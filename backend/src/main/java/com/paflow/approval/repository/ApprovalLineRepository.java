package com.paflow.approval.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.paflow.approval.entity.ApprovalLine;
import com.paflow.approval.entity.LineStatus;

/*
 * [폴더] approval/repository : 결재 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 결재선을 DB에서 꺼내고 저장함
 */
public interface ApprovalLineRepository extends JpaRepository<ApprovalLine, Integer> {

    // [역할] 문서 하나의 결재선을 1차부터 순서대로 가져옴
    List<ApprovalLine> findByDocumentIdOrderByStepNoAsc(Integer documentId);

    // [역할] 이 사람이 결재할 차례인 줄을, 먼저 올라온 문서부터 가져옴
    @Query("select l from ApprovalLine l "
            + "join fetch l.document d "
            + "join fetch d.drafter "
            + "where l.approver.id = :approverId and l.status = :status "
            + "order by d.submittedAt asc")
    List<ApprovalLine> findPendingByApproverId(@Param("approverId") Integer approverId,
            @Param("status") LineStatus status);
}
