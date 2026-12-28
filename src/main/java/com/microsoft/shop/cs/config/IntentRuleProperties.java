package com.microsoft.shop.cs.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 意图关键词规则配置（外置到 application.yml，便于调整而不改代码）
 *
 * 顺序即同分时的优先级；关键词按长度加权（越长越具体，权重越高）。
 */
@Component
@ConfigurationProperties(prefix = "intent")
public class IntentRuleProperties {

    /** 命中分数低于该阈值时走兜底 */
    private double minScore = 2.0;

    /** 意图名 -> 关键词列表 */
    private Map<String, List<String>> rules = new LinkedHashMap<>();

    public double getMinScore() {
        return minScore;
    }

    public void setMinScore(double minScore) {
        this.minScore = minScore;
    }

    public Map<String, List<String>> getRules() {
        return rules;
    }

    public void setRules(Map<String, List<String>> rules) {
        this.rules = rules;
    }
}
