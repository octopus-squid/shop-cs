package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.microsoft.shop.cs.domain.entity.Faq;
import com.microsoft.shop.cs.domain.vo.FaqVO;
import com.microsoft.shop.cs.mapper.FaqMapper;
import com.microsoft.shop.cs.service.impl.FaqServiceImpl;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * FAQ 打分检索单元测试
 */
@ExtendWith(MockitoExtension.class)
class FaqServiceImplTest {

    @Mock
    private FaqMapper faqMapper;

    private FaqService faqService;

    @BeforeEach
    void setUp() {
        faqService = new FaqServiceImpl(faqMapper);
    }

    private Faq faq(long id, String question, String keywords) {
        Faq f = new Faq();
        f.setId(id);
        f.setCategory("售后");
        f.setQuestion(question);
        f.setAnswer("答复" + id);
        f.setKeywords(keywords);
        return f;
    }

    @Test
    void keywordScoringToleratesExtraWords() {
        when(faqMapper.selectList(any())).thenReturn(Arrays.asList(
                faq(1, "退款多久能到账？", "退款 到账 时间 工作日"),
                faq(2, "七天无理由退货怎么申请？", "退货 退款 七天")));

        List<FaqVO> results = faqService.search("退款多久到账");
        assertEquals(2, results.size());
        assertTrue(results.get(0).getScore() > results.get(1).getScore());
        assertEquals(1L, results.get(0).getId());
    }

    @Test
    void noMatchReturnsEmpty() {
        when(faqMapper.selectList(any())).thenReturn(
                Collections.singletonList(faq(1, "如何开具发票？", "发票 开具")));
        assertTrue(faqService.search("今天天气怎么样").isEmpty());
    }

    @Test
    void blankKeywordReturnsAll() {
        when(faqMapper.selectList(any())).thenReturn(
                Collections.singletonList(faq(1, "如何开具发票？", "发票 开具")));
        assertEquals(1, faqService.search("  ").size());
    }
}
