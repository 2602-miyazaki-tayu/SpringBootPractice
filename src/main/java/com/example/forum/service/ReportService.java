package com.example.forum.service;

import com.example.forum.controller.form.ReportForm;
import com.example.forum.repository.ReportRepository;
import com.example.forum.repository.entity.Report;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {
    @Autowired
    ReportRepository reportRepository;

    /*
     * レコード全件取得処理
     */
    public List<ReportForm> findAllReport() {
        List<Report> results = reportRepository.findAll();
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

}

