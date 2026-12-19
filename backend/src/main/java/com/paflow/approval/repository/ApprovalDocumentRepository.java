package com.paflow.approval.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.paflow.approval.entity.ApprovalDocument;

public interface ApprovalDocumentRepository extends JpaRepository<ApprovalDocument, Integer> {

}
