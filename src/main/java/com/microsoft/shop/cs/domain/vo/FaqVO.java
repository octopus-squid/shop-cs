package com.microsoft.shop.cs.domain.vo;

/**
 * FAQ 检索结果 VO，带相似度分数
 */
public class FaqVO {

    private Long id;

    private String category;

    private String question;

    private String answer;

    /** 简单关键词匹配得分（原型阶段，非向量相似度） */
    private double score;

    public FaqVO() {
    }

    public FaqVO(Long id, String category, String question, String answer, double score) {
        this.id = id;
        this.category = category;
        this.question = question;
        this.answer = answer;
        this.score = score;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
