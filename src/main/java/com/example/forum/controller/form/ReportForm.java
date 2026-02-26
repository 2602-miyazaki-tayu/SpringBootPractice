package com.example.forum.controller.form;

import java.util.ArrayList;
import java.util.List;

public class ReportForm {

    private int id;
    private String content;

    /**
     * 投稿に紐づくコメント一覧
     * - top画面で「投稿の下にコメントを表示」するために追加
     */
    private List<ReportCommentForm> comments = new ArrayList<>();

    // getter
    public int getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public List<ReportCommentForm> getComments() {
        return comments;
    }

    // setter
    public void setId(int id) {
        this.id = id;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setComments(List<ReportCommentForm> comments) {
        this.comments = comments;
    }
}