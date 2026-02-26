package com.example.forum.repository;

import com.example.forum.repository.entity.ReportComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportCommentRepository extends JpaRepository<ReportComment, Integer> {

    /**
     * 指定投稿に紐づくコメントを、更新日時の降順で取得する
     * （要件：コメント更新日時でソートするため）
     */
    List<ReportComment> findByReportIdOrderByUpdatedAtDesc(int reportId);
}