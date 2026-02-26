package com.example.forum.controller;

import com.example.forum.controller.form.ReportCommentForm;
import com.example.forum.controller.form.ReportForm;
import com.example.forum.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ForumController {
    @Autowired
    ReportService reportService;

    /*
     * 投稿内容表示処理
     */
    @GetMapping
    public ModelAndView top(
            // 日付絞り込み用（任意）
            // 例: /?from=2026-02-01&to=2026-02-26
            @RequestParam(value = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,

            @RequestParam(value = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        ModelAndView mav = new ModelAndView();

        // 投稿を全件取得（※日付指定がある場合は絞り込み）
        List<ReportForm> contentData = reportService.findReportsByDate(from, to);

        // 投稿ごとにコメントを取得して詰める
        // どの投稿のコメントかは「投稿id（主キー）」で特定する
        for (int i = 0; i < contentData.size(); i++) {
            ReportForm report = contentData.get(i);
            report.setComments(reportService.findCommentsByReportId(report.getId()));
        }

        // 画面遷移先を指定
        mav.setViewName("/top");

        // 投稿データオブジェクトを保管
        mav.addObject("contents", contentData);

        // 日付入力の値を画面に戻す（フォーム値保持用）
        mav.addObject("from", from);
        mav.addObject("to", to);

        return mav;
    }

    /*
     * 新規投稿画面表示
     */
    @GetMapping("/new")
    public ModelAndView newContent() {
        ModelAndView mav = new ModelAndView();
        // form用の空のentityを準備
        ReportForm reportForm = new ReportForm();
        // 画面遷移先を指定
        mav.setViewName("/new");
        // 準備した空のFormを保管
        mav.addObject("formModel", reportForm);
        return mav;
    }

    /*
     * 新規投稿処理
     */
    @PostMapping("/add")
    public ModelAndView addContent(@ModelAttribute("formModel") ReportForm reportForm){
        // 投稿をテーブルに格納
        reportService.saveReport(reportForm);
        // rootへリダイレクト
        return new ModelAndView("redirect:/");
    }

    /*
     * 投稿削除処理（物理削除）
     */
    @PostMapping("/delete")
    public ModelAndView deleteContent(
            // 画面から送られてきた「id」を受け取る
            // hiddenで送信された値がここに入る
            @RequestParam("id") int id) {

        // Serviceに削除処理を依頼
        // id（主キー）で削除対象レコードを特定する
        reportService.deleteReportById(id);

        // 削除後は一覧画面へリダイレクト
        // 再読み込みして最新状態を表示するため redirect を使う
        return new ModelAndView("redirect:/");
    }

    /*
     * 編集画面表示処理
     */
    @GetMapping("/edit/{id}")
    public ModelAndView editContent(
            // URLに含まれる id を受け取る
            // 例: /edit/3
            @PathVariable int id) {

        ModelAndView mav = new ModelAndView();

        // idで対象レコードを取得
        ReportForm reportForm = reportService.findReportById(id);

        // edit.html に遷移
        mav.setViewName("/edit");

        // 取得したデータを画面へ渡す
        mav.addObject("formModel", reportForm);

        return mav;
    }

    /*
     * 投稿更新処理
     */
    @PostMapping("/update")
    public ModelAndView updateContent(
            // フォームの内容を受け取る
            @ModelAttribute("formModel") ReportForm reportForm) {

        // Serviceに更新処理を投げる
        reportService.updateReport(reportForm);

        // 更新後は一覧画面へ
        return new ModelAndView("redirect:/");
    }

    /*
     * コメント追加処理
     */
    @PostMapping("/comment/add")
    public ModelAndView addComment(
            // フォームの内容を受け取る
            // reportId（どの投稿に対するコメントか）と content（コメント本文）を受け取る
            @ModelAttribute ReportCommentForm commentForm) {

        // Serviceにコメント追加処理を投げる
        // reportId（外部キー）で「どの投稿へのコメントか」を特定する
        reportService.addComment(commentForm);

        // 追加後は一覧画面へ
        return new ModelAndView("redirect:/");
    }

    /*
     * コメント編集画面表示処理
     */
    @GetMapping("/comment/edit/{id}")
    public ModelAndView editComment(
            // URLに含まれる コメントid（主キー）を受け取る
            // 例: /comment/edit/5
            @PathVariable int id) {

        ModelAndView mav = new ModelAndView();

        // コメントidで編集対象コメントを取得
        ReportCommentForm commentForm = reportService.findCommentById(id);

        // comment_edit.html に遷移
        mav.setViewName("/comment_edit");

        // 取得したデータを画面へ渡す
        mav.addObject("formModel", commentForm);

        return mav;
    }

    /*
     * コメント更新処理
     */
    @PostMapping("/comment/update")
    public ModelAndView updateComment(
            // フォームの内容を受け取る
            // id（コメント主キー）で更新対象を特定するため、hiddenで送られてくる想定
            @ModelAttribute("formModel") ReportCommentForm commentForm) {

        // Serviceにコメント更新処理を投げる
        reportService.updateComment(commentForm);

        // 更新後は一覧画面へ
        return new ModelAndView("redirect:/");
    }

    /*
     * コメント削除処理（物理削除）
     */
    @PostMapping("/comment/delete")
    public ModelAndView deleteComment(
            // 画面から送られてきた「コメントid」を受け取る
            // hiddenで送信された値がここに入る
            @RequestParam("id") int id) {

        // Serviceに削除処理を依頼
        // id（コメント主キー）で削除対象レコードを特定する
        reportService.deleteCommentById(id);

        // 削除後は一覧画面へリダイレクト
        return new ModelAndView("redirect:/");
    }

}