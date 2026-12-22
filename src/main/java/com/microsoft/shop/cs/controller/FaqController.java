package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.vo.FaqVO;
import com.microsoft.shop.cs.service.FaqService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * FAQ 检索接口
 */
@RestController
@RequestMapping("/api/faqs")
@Tag(name = "FAQ", description = "FAQ 文档检索接口（原型阶段关键词匹配）")
public class FaqController {

    private final FaqService faqService;

    public FaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    @GetMapping("/search")
    @Operation(summary = "按关键词检索 FAQ", description = "返回按相关度降序排列的 FAQ 列表")
    public Result<List<FaqVO>> search(@RequestParam String keyword) {
        return Result.ok(faqService.search(keyword));
    }

    @GetMapping
    @Operation(summary = "查询全部 FAQ")
    public Result<List<FaqVO>> listAll() {
        return Result.ok(faqService.listAll());
    }
}
