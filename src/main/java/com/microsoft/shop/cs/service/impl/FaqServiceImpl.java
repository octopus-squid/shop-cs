package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.domain.entity.Faq;
import com.microsoft.shop.cs.domain.vo.FaqVO;
import com.microsoft.shop.cs.mapper.FaqMapper;
import com.microsoft.shop.cs.service.FaqService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * FAQ 检索服务实现
 *
 * 原型阶段采用「关键词包含计数」的简单打分，不引入向量数据库：
 * 命中关键词越多，得分越高。后续可替换为 Embedding + 余弦相似度。
 */
@Service
public class FaqServiceImpl implements FaqService {

    private final FaqMapper faqMapper;

    public FaqServiceImpl(FaqMapper faqMapper) {
        this.faqMapper = faqMapper;
    }

    @Override
    public List<FaqVO> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAll();
        }

        List<Faq> all = faqMapper.selectList(new LambdaQueryWrapper<>());
        List<FaqVO> results = new ArrayList<>();

        for (Faq faq : all) {
            double score = score(faq, keyword);
            if (score > 0) {
                results.add(new FaqVO(faq.getId(), faq.getCategory(), faq.getQuestion(),
                        faq.getAnswer(), score));
            }
        }

        results.sort(Comparator.comparingDouble(FaqVO::getScore).reversed());
        return results;
    }

    @Override
    public FaqVO searchTopOne(String keyword) {
        List<FaqVO> results = search(keyword);
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public List<FaqVO> listAll() {
        List<Faq> all = faqMapper.selectList(new LambdaQueryWrapper<>());
        List<FaqVO> results = new ArrayList<>();
        for (Faq faq : all) {
            results.add(new FaqVO(faq.getId(), faq.getCategory(), faq.getQuestion(),
                    faq.getAnswer(), 0));
        }
        return results;
    }

    /**
     * 简单打分：把 FAQ 的关键词（空格分隔）逐一与用户问题比对，命中即加分。
     * 相比整句包含，分词匹配能容忍用户多字/少字（如"退款多久到账"命中"退款多久能到账"）。
     */
    private double score(Faq faq, String question) {
        if (question == null || question.trim().isEmpty()) {
            return 0;
        }
        String lowerQuestion = question.toLowerCase();
        double score = 0;

        // 1. FAQ 关键词命中用户问题（权重最高）
        String keywords = faq.getKeywords();
        if (keywords != null) {
            for (String keyword : keywords.split("\\s+")) {
                if (!keyword.isEmpty() && lowerQuestion.contains(keyword.toLowerCase())) {
                    score += 3;
                }
            }
        }

        // 2. FAQ 问题与用户问题互相包含（整句命中）
        String faqQuestion = faq.getQuestion() == null ? "" : faq.getQuestion().toLowerCase();
        if (!faqQuestion.isEmpty()
                && (faqQuestion.contains(lowerQuestion) || lowerQuestion.contains(faqQuestion))) {
            score += 2;
        }

        return score;
    }
}
