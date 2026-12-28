package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.shop.cs.config.IntentRuleProperties;
import com.microsoft.shop.cs.domain.enums.IntentType;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 意图分类单元测试：覆盖独立意图、混合意图按分数分流、低于阈值兜底
 */
class IntentClassifierTest {

    private IntentClassifier classifier;

    @BeforeEach
    void setUp() {
        IntentRuleProperties properties = new IntentRuleProperties();
        properties.setMinScore(2);
        Map<String, List<String>> rules = new LinkedHashMap<>();
        rules.put("HUMAN_AGENT", Arrays.asList("转人工", "人工客服"));
        rules.put("LOGISTICS_QUERY", Arrays.asList("物流", "快递"));
        rules.put("ORDER_QUERY", Arrays.asList("订单"));
        rules.put("AFTER_SALE_POLICY", Arrays.asList("退货", "退款", "退"));
        properties.setRules(rules);
        classifier = new IntentClassifier(properties);
    }

    @Test
    void humanAgentIsIndependentIntent() {
        IntentClassifier.IntentDecision d = classifier.classify("我要转人工");
        assertEquals(IntentType.HUMAN_AGENT, d.getIntent());
    }

    @Test
    void mixedIntentRoutesByScore() {
        // “退物流”：退款关键词“退”权重1，物流关键词“物流”权重2 → 物流胜出
        IntentClassifier.IntentDecision d = classifier.classify("退物流");
        assertEquals(IntentType.LOGISTICS_QUERY, d.getIntent());
        assertTrue(d.getConfidence() > 0 && d.getConfidence() <= 1);
    }

    @Test
    void lowScoreFallsBack() {
        // 仅命中单字“退”，得分1 < 阈值2
        assertEquals(IntentType.FALLBACK, classifier.classify("退").getIntent());
        assertEquals(IntentType.FALLBACK, classifier.classify("今天天气怎么样").getIntent());
        assertEquals(IntentType.FALLBACK, classifier.classify("").getIntent());
    }

    @Test
    void orderAndPolicyRouteCorrectly() {
        assertEquals(IntentType.ORDER_QUERY, classifier.classify("我的订单 SO20261215001 什么状态").getIntent());
        assertEquals(IntentType.AFTER_SALE_POLICY, classifier.classify("退款多久到账").getIntent());
    }
}
