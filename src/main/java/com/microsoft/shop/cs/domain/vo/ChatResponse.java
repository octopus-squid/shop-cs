package com.microsoft.shop.cs.domain.vo;

import com.microsoft.shop.cs.domain.enums.IntentType;
import java.util.List;

/**
 * 客服问答响应 VO
 */
public class ChatResponse {

    private String question;

    private String answer;

    private String sessionId;

    /** 识别出的意图 */
    private IntentType intent;

    /** 回答来源：FAQ / DATABASE / FALLBACK / HUMAN_AGENT */
    private String source;

    /** 意图置信度（最高意图得分 / 全部命中得分，0~1） */
    private Double confidence;

    /** 命中的 FAQ（FAQ 类问答时返回） */
    private List<FaqVO> relatedFaqs;

    public ChatResponse() {
    }

    public ChatResponse(String question, String answer, String sessionId) {
        this.question = question;
        this.answer = answer;
        this.sessionId = sessionId;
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

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public IntentType getIntent() {
        return intent;
    }

    public void setIntent(IntentType intent) {
        this.intent = intent;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public List<FaqVO> getRelatedFaqs() {
        return relatedFaqs;
    }

    public void setRelatedFaqs(List<FaqVO> relatedFaqs) {
        this.relatedFaqs = relatedFaqs;
    }
}
