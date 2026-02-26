package com.example.forum.service;

import com.example.forum.controller.form.ReportCommentForm;
import com.example.forum.controller.form.ReportForm;
import com.example.forum.repository.ReportCommentRepository;
import com.example.forum.repository.ReportRepository;
import com.example.forum.repository.entity.Report;
import com.example.forum.repository.entity.ReportComment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {
    @Autowired
    ReportRepository reportRepository;

    @Autowired
    ReportCommentRepository reportCommentRepository;

    /*
     * レコード全件取得処理
     */
    public List<ReportForm> findAllReport() {
        List<Report> results = reportRepository.findAll();
        List<ReportForm> reports = setReportForm(results);
        return reports;
    }

    /*
     * 日付で投稿を絞り込んで取得
     */
    public List<ReportForm> findReportsByDate(LocalDate from, LocalDate to) {

        List<Report> results;

        // from/to が両方入力されている場合のみ絞り込みを行う
        if (from != null && to != null) {

            // LocalDate → LocalDateTime に変換（1日の開始〜終了までを検索対象にする）
            LocalDateTime fromDt = from.atStartOfDay();
            LocalDateTime toDt = to.atTime(LocalTime.MAX);

            // createdAt の範囲で絞り込んで取得（新しい順）
            results = reportRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(fromDt, toDt);

        } else {
            // 条件が無い場合は全件（新しい順）
            results = reportRepository.findAllByOrderByCreatedAtDesc();
        }

        List<ReportForm> reports = setReportForm(results);
        return reports;
    }

    /*
     * DBから取得したデータをFormに設定
     */
    private List<ReportForm> setReportForm(List<Report> results) {
        List<ReportForm> reports = new ArrayList<>();

        for (int i = 0; i < results.size(); i++) {
            ReportForm report = new ReportForm();
            Report result = results.get(i);
            report.setId(result.getId());
            report.setContent(result.getContent());
            reports.add(report);
        }
        return reports;
    }

    /*
     * レコード追加
     */
    public void saveReport(ReportForm reqReport) {
        Report saveReport = setReportEntity(reqReport);
        reportRepository.save(saveReport);
    }

    /*
     * リクエストから取得した情報をEntityに設定
     */
    private Report setReportEntity(ReportForm reqReport) {
        Report report = new Report();
        report.setId(reqReport.getId());
        report.setContent(reqReport.getContent());
        return report;
    }

    /*
     * レコード削除（物理削除）
     */
    public void deleteReportById(int id) {

        // 主キーidを使って削除する
        reportRepository.deleteById(id);
    }

    /*
     * idを指定して1件取得
     */
    public ReportForm findReportById(int id) {

        // DBからidで検索
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("指定IDが存在しません"));

        // Entity → Form に詰め替え
        ReportForm form = new ReportForm();
        form.setId(report.getId());
        form.setContent(report.getContent());

        return form;
    }

    /*
     * レコード更新処理
     */
    public void updateReport(ReportForm reqReport) {

        // idで更新対象を取得
        Report report = reportRepository.findById(reqReport.getId())
                .orElseThrow(() -> new RuntimeException("指定IDが存在しません"));

        // 更新したい項目だけ書き換える
        report.setContent(reqReport.getContent());

        // save() を呼ぶと更新SQLが実行される
        reportRepository.save(report);
    }

    /*
     * 投稿IDを指定してコメント一覧を取得
     */
    public List<ReportCommentForm> findCommentsByReportId(int reportId) {

        // どの投稿のコメントかは reportId（外部キー）で特定する
        // 更新日時の降順で取得する（最新コメントが上に来る）
        List<ReportComment> results = reportCommentRepository.findByReportIdOrderByUpdatedAtDesc(reportId);

        // Entity → Form に詰め替え
        List<ReportCommentForm> comments = new ArrayList<>();

        for (int i = 0; i < results.size(); i++) {
            ReportComment result = results.get(i);

            ReportCommentForm form = new ReportCommentForm();
            form.setId(result.getId());
            form.setReportId(result.getReportId());
            form.setContent(result.getContent());

            comments.add(form);
        }

        return comments;
    }

    /*
     * コメント追加
     */
    public void addComment(ReportCommentForm reqComment) {

        // フォームから受け取った情報をEntityに詰め替える
        ReportComment comment = new ReportComment();
        comment.setReportId(reqComment.getReportId());
        comment.setContent(reqComment.getContent());

        // DBへ保存
        reportCommentRepository.save(comment);
    }

    /*
     * コメントidを指定して1件取得
     */
    public ReportCommentForm findCommentById(int id) {

        // DBからコメントid（主キー）で検索
        ReportComment comment = reportCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("指定IDが存在しません"));

        // Entity → Form に詰め替え
        ReportCommentForm form = new ReportCommentForm();
        form.setId(comment.getId());
        form.setReportId(comment.getReportId());
        form.setContent(comment.getContent());

        return form;
    }

    /*
     * コメント更新処理
     */
    public void updateComment(ReportCommentForm reqComment) {

        // idで更新対象のコメントを取得
        ReportComment comment = reportCommentRepository.findById(reqComment.getId())
                .orElseThrow(() -> new RuntimeException("指定IDが存在しません"));

        // 更新したい項目だけ書き換える
        comment.setContent(reqComment.getContent());

        // save() を呼ぶと更新SQLが実行される
        reportCommentRepository.save(comment);
    }

    /*
     * コメント削除（物理削除）
     */
    public void deleteCommentById(int id) {

        // 主キーidを使って削除する
        reportCommentRepository.deleteById(id);
    }

}