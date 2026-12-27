package com.paflow.approval.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.approval.entity.ApprovalDocument;

/*
 * [폴더] approval/repository : 결재 - DB에서 꺼내고 저장하는 곳. 판단은 하지 않음
 * [역할] 결재 문서를 DB에서 꺼내고 저장함
 */
public interface ApprovalDocumentRepository extends JpaRepository<ApprovalDocument, Integer> {

    // [역할] 한 사람이 쓴 문서를 페이지로 나눠 가져옴
    Page<ApprovalDocument> findByDrafterId(Integer drafterId, Pageable pageable);
}
