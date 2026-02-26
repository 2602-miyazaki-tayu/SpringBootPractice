package com.example.forum.controller.form;

public class ReportCommentForm {

    /** コメント主キー（編集/削除対象の特定に使う） */
    private int id;

    /** どの投稿に属するか（外部キー） */
    private int reportId;

    /** コメント本文 */
    private String content;

    // getter
    public int getId() {
        return id;
    }

    public int getReportId() {
        return reportId;
    }

    public String getContent() {
        return content;
    }

    // setter
    public void setId(int id) {
        this.id = id;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public void setContent(String content) {
        this.content = content;
    }
}