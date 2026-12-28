package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.config.IntentRuleProperties;
import com.microsoft.shop.cs.domain.dto.ChatRequest;
import com.microsoft.shop.cs.domain.enums.IntentType;
import com.microsoft.shop.cs.domain.vo.ChatResponse;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.domain.vo.OrderVO;
import com.microsoft.shop.cs.service.impl.ChatServiceImpl;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 客服问答分流单元测试：转人工、订单/物流查库、FAQ、兜底、异常演示
 */
@ExtendWith(MockitoExtension.class)
class ChatServiceImplTest {

    @Mock
    private FaqService faqService;
    @Mock
    private OrderService orderService;

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        IntentRuleProperties props = new IntentRuleProperties();
        props.setMinScore(2);
        Map<String, List<String>> rules = new LinkedHashMap<>();
        rules.put("HUMAN_AGENT", Arrays.asList("转人工", "人工客服"));
        rules.put("LOGISTICS_QUERY", Arrays.asList("物流", "快递"));
        rules.put("ORDER_QUERY", Arrays.asList("订单"));
        rules.put("AFTER_SALE_POLICY", Arrays.asList("退款", "退货"));
        rules.put("FAQ", Arrays.asList("发票"));
        props.setRules(rules);
        chatService = new ChatServiceImpl(faqService, orderService, new IntentClassifier(props));
    }

    private ChatRequest req(String question) {
        ChatRequest r = new ChatRequest();
        r.setQuestion(question);
        r.setSessionId("unit-test");
        return r;
    }

    @Test
    void humanAgentBranch() {
        ChatResponse res = chatService.ask(req("我要转人工"));
        assertEquals(IntentType.HUMAN_AGENT, res.getIntent());
        assertEquals("HUMAN_AGENT", res.getSource());
    }

    @Test
    void fallbackBranch() {
        ChatResponse res = chatService.ask(req("今天天气怎么样"));
        assertEquals(IntentType.FALLBACK, res.getIntent());
        assertEquals("FALLBACK", res.getSource());
    }

    @Test
    void orderQueryBranch() {
        OrderVO order = new OrderVO();
        order.setOrderNo("SO20261215001");
        order.setStatus("已发货");
        order.setTotalAmount(new java.math.BigDecimal("6098.50"));
        OrderDetailVO detail = new OrderDetailVO();
        detail.setOrder(order);
        detail.setLatestTrace("暂无物流轨迹，请稍后再查");
        when(orderService.getDetailByOrderNo("SO20261215001")).thenReturn(detail);

        ChatResponse res = chatService.ask(req("我的订单 SO20261215001 什么状态"));
        assertEquals(IntentType.ORDER_QUERY, res.getIntent());
        assertEquals("DATABASE", res.getSource());
        assertEquals(false, res.getAnswer().contains("最新物流"));
    }

    @Test
    void faqBranch() {
        when(faqService.search("退款多久到账")).thenReturn(Collections.emptyList());
        ChatResponse res = chatService.ask(req("退款多久到账"));
        assertEquals(IntentType.AFTER_SALE_POLICY, res.getIntent());
        assertEquals("FAQ", res.getSource());
    }

    @Test
    void businessExceptionDemo() {
        assertThrows(BusinessException.class, () -> chatService.ask(req("错误演示")));
    }
}
