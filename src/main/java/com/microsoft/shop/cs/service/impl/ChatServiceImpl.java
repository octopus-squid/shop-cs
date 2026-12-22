package com.microsoft.shop.cs.service.impl;

import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.domain.dto.ChatRequest;
import com.microsoft.shop.cs.domain.entity.Order;
import com.microsoft.shop.cs.domain.enums.IntentType;
import com.microsoft.shop.cs.domain.vo.ChatResponse;
import com.microsoft.shop.cs.domain.vo.FaqVO;
import com.microsoft.shop.cs.domain.vo.OrderDetailVO;
import com.microsoft.shop.cs.service.ChatService;
import com.microsoft.shop.cs.service.FaqService;
import com.microsoft.shop.cs.service.OrderService;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * 客服问答服务实现
 *
 * 原型阶段不接大模型，使用关键词规则做意图判断，演示架构设计中数据流的三条分支：
 * 1. 数据库可查类：订单/物流/售后进度 → 调 Service 查库
 * 2. FAQ 文档类：售后政策/常见问题 → 调 FaqService 检索
 * 3. 兜底类：未识别意图 → 返回兜底话术
 */
@Service
public class ChatServiceImpl implements ChatService {

    private final FaqService faqService;
    private final OrderService orderService;

    /** 订单号格式：SO 开头 + 数字，如 SO20261215001 */
    private static final Pattern ORDER_NO_PATTERN = Pattern.compile("SO\\d{8,}");

    public ChatServiceImpl(FaqService faqService, OrderService orderService) {
        this.faqService = faqService;
        this.orderService = orderService;
    }

    @Override
    public ChatResponse ask(ChatRequest request) {
        String question = request.getQuestion();

        // 保留原有业务异常演示入口
        if (question.contains("错误演示")) {
            throw new BusinessException("这是演示用的业务异常");
        }

        String sessionId = request.getSessionId() == null ? "demo-session" : request.getSessionId();
        IntentType intent = detectIntent(question);
        ChatResponse response = new ChatResponse(question, null, sessionId);
        response.setIntent(intent);

        switch (intent) {
            case ORDER_QUERY:
                return handleOrderQuery(question, response);
            case LOGISTICS_QUERY:
                return handleLogisticsQuery(question, response);
            case AFTER_SALE_POLICY:
                return handleFaqIntent(question, response, "售后政策");
            case FAQ:
                return handleFaqIntent(question, response, null);
            case FALLBACK:
            default:
                response.setSource("FALLBACK");
                response.setAnswer("抱歉，我暂时无法理解您的问题。您可以尝试询问订单状态、物流进度、退货退款政策等，"
                        + "或回复“转人工”联系人工客服。");
                return response;
        }
    }

    /**
     * 意图判断：关键词规则（原型阶段替代大模型意图识别）
     */
    private IntentType detectIntent(String question) {
        if (question.contains("转人工") || question.contains("人工客服")) {
            return IntentType.FALLBACK;
        }
        if (question.contains("物流") || question.contains("快递") || question.contains("运单")) {
            return IntentType.LOGISTICS_QUERY;
        }
        if (question.contains("订单") || question.contains("下单") || question.contains("买了")) {
            return IntentType.ORDER_QUERY;
        }
        if (question.contains("退货") || question.contains("退款") || question.contains("换货")) {
            return IntentType.AFTER_SALE_POLICY;
        }
        if (question.contains("发票") || question.contains("配送") || question.contains("七天")
                || question.contains("保修") || question.contains("发货")) {
            return IntentType.FAQ;
        }
        return IntentType.FALLBACK;
    }

    /**
     * 从问题中提取订单号
     */
    private String extractOrderNo(String question) {
        Matcher matcher = ORDER_NO_PATTERN.matcher(question.toUpperCase());
        return matcher.find() ? matcher.group() : null;
    }

    /**
     * 订单查询分支：数据库可查类
     */
    private ChatResponse handleOrderQuery(String question, ChatResponse response) {
        String orderNo = extractOrderNo(question);
        response.setSource("DATABASE");
        if (orderNo == null) {
            response.setAnswer("请提供订单号（格式如 SO20261215001），我来帮您查询订单状态。");
            return response;
        }
        OrderDetailVO detail = orderService.getDetailByOrderNo(orderNo);
        Order order = detail.getOrder();
        String answer = String.format("订单 %s 当前状态：%s，金额 ¥%s。",
                order.getOrderNo(), order.getStatus(), order.getTotalAmount());
        if (detail.getLatestTrace() != null) {
            answer += " 最新物流：" + detail.getLatestTrace() + "。";
        }
        response.setAnswer(answer);
        return response;
    }

    /**
     * 物流查询分支：数据库可查类
     */
    private ChatResponse handleLogisticsQuery(String question, ChatResponse response) {
        String orderNo = extractOrderNo(question);
        response.setSource("DATABASE");
        if (orderNo == null) {
            response.setAnswer("请提供订单号（格式如 SO20261215001），我来帮您查询物流进度。");
            return response;
        }
        OrderDetailVO detail = orderService.getDetailByOrderNo(orderNo);
        String answer = String.format("订单 %s 的物流状态：%s。最新轨迹：%s。",
                orderNo, detail.getLogisticsStatus(), detail.getLatestTrace());
        response.setAnswer(answer);
        return response;
    }

    /**
     * FAQ 检索分支：文档检索类
     */
    private ChatResponse handleFaqIntent(String question, ChatResponse response, String category) {
        List<FaqVO> faqs = faqService.search(question);
        response.setSource("FAQ");
        response.setRelatedFaqs(faqs);
        if (faqs.isEmpty() || faqs.get(0).getScore() < 1) {
            response.setAnswer("抱歉，没有找到相关问题解答。" + FALLBACK_HINT);
            return response;
        }
        FaqVO top = faqs.get(0);
        response.setAnswer(top.getAnswer() + FALLBACK_HINT);
        return response;
    }

    private static final String FALLBACK_HINT = " 如果没能解决您的问题，可以回复“转人工”联系人工客服。";
}
