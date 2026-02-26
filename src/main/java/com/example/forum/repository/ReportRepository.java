package com.example.forum.repository;

import com.example.forum.repository.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Integer> {

    /** 投稿を新しい順で取得（絞り込みなしの一覧用） */
    List<Report> findAllByOrderByCreatedAtDesc();

    /** createdAt の期間で絞り込んで新しい順で取得（要件：日付絞り込み） */
    List<Report> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime from, LocalDateTime to);
}