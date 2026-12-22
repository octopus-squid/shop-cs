package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.dto.ChatRequest;
import com.microsoft.shop.cs.domain.vo.ChatResponse;
import com.microsoft.shop.cs.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客服问答接口
 */
@RestController
@RequestMapping("/api/chat")
@Tag(name = "客服问答", description = "智能客服问答相关接口")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/ask")
    @Operation(summary = "智能问答", description = "意图判断后分流：订单/物流查库、FAQ 检索、未识别走兜底")
    public Result<ChatResponse> ask(@Valid @RequestBody ChatRequest request) {
        return Result.ok(chatService.ask(request));
    }
}
