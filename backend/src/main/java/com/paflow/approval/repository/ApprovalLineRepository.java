package com.paflow.approval.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.approval.entity.ApprovalLine;

public interface ApprovalLineRepository extends JpaRepository<ApprovalLine, Integer> {

    List<ApprovalLine> findByDocumentIdOrderByStepNoAsc(Integer documentId);
}
