package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.config.IntentRuleProperties;
import com.microsoft.shop.cs.domain.enums.IntentType;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * 意图分类器：基于外置关键词表的加权打分，取代顺序 contains 判断
 *
 * 规则：
 * 1. 对每个意图，累加命中关键词的权重（关键词长度即权重，长词更具体）。
 * 2. 取得分最高的意图；同分时按配置顺序（LinkedHashMap）决定优先级。
 * 3. 最高分低于阈值 intent.min-score 时归为 FALLBACK。
 * 4. 混合意图（如“退物流”）由得分高低自动分流，不再由代码顺序决定。
 * 5. 置信度 = 最高意图得分 / 全部命中得分之和（0~1），混合意图时能直观看出分流依据。
 */
@Component
public class IntentClassifier {

    private final IntentRuleProperties properties;

    public IntentClassifier(IntentRuleProperties properties) {
        this.properties = properties;
    }

    /** 分类，返回意图、得分与置信度 */
    public IntentDecision classify(String question) {
        if (question == null || question.trim().isEmpty()) {
            return new IntentDecision(IntentType.FALLBACK, 0, 1.0);
        }

        String lower = question.toLowerCase(Locale.ROOT);
        Map<IntentType, Double> scores = new LinkedHashMap<>();

        for (Map.Entry<String, List<String>> entry : properties.getRules().entrySet()) {
            IntentType type = parseType(entry.getKey());
            if (type == null) {
                continue;
            }
            double score = 0;
            List<String> keywords = entry.getValue();
            if (keywords != null) {
                for (String keyword : keywords) {
                    if (keyword != null && !keyword.isEmpty()
                            && lower.contains(keyword.toLowerCase(Locale.ROOT))) {
                        score += keyword.length();
                    }
                }
            }
            scores.put(type, score);
        }

        IntentType best = IntentType.FALLBACK;
        double bestScore = 0;
        double totalScore = 0;
        for (Map.Entry<IntentType, Double> e : scores.entrySet()) {
            totalScore += e.getValue();
            if (e.getValue() > bestScore) {
                best = e.getKey();
                bestScore = e.getValue();
            }
        }

        double confidence = totalScore <= 0 ? 1.0 : round(bestScore / totalScore);
        if (bestScore < properties.getMinScore()) {
            return new IntentDecision(IntentType.FALLBACK, bestScore, confidence);
        }
        return new IntentDecision(best, bestScore, confidence);
    }

    private IntentType parseType(String name) {
        try {
            return IntentType.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    /** 意图判定结果 */
    public static class IntentDecision {
        private final IntentType intent;
        private final double score;
        private final double confidence;

        public IntentDecision(IntentType intent, double score, double confidence) {
            this.intent = intent;
            this.score = score;
            this.confidence = confidence;
        }

        public IntentType getIntent() {
            return intent;
        }

        public double getScore() {
            return score;
        }

        public double getConfidence() {
            return confidence;
        }
    }
}
