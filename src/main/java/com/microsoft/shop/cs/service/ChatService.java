package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.domain.dto.ChatRequest;
import com.microsoft.shop.cs.domain.vo.ChatResponse;

/**
 * 客服问答服务接口
 */
public interface ChatService {

    /**
     * 回答用户问题：意图判断 → 数据库/FAQ/兜底三分支 → 返回结果
     */
    ChatResponse ask(ChatRequest request);
}
