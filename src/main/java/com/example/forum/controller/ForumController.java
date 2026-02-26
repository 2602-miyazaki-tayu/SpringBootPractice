package com.example.forum.controller;

import com.example.forum.controller.form.ReportForm;
import com.example.forum.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class ForumController {
    @Autowired
    ReportService reportService;

    /*
     * 投稿内容表示処理
     */
    @GetMapping
    public ModelAndView top() {
        ModelAndView mav = new ModelAndView();
        // 投稿を全件取得
        List<ReportForm> contentData = reportService.findAllReport();
        // 画面遷移先を指定
        mav.setViewName("/top");
        // 投稿データオブジェクトを保管
        mav.addObject("contents", contentData);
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


}

