package com.microsoft.shop.cs.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.domain.dto.UserQuery;
import com.microsoft.shop.cs.domain.vo.UserVO;
import com.microsoft.shop.cs.service.UserService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 用户接口 MockMvc 单元测试：脱敏 JSON、分页参数绑定与校验
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private UserVO userVO() {
        UserVO vo = new UserVO();
        vo.setId(1001L);
        vo.setUsername("zhangsan");
        vo.setNicknameMasked("张*");
        vo.setPhoneMasked("138****0001");
        vo.setEmailMasked("z***@example.com");
        vo.setStatus(1);
        vo.setCreateTime(LocalDateTime.of(2026, 12, 1, 9, 0));
        return vo;
    }

    @Test
    void detailReturnsMaskedJsonWithoutRawSensitiveValues() throws Exception {
        when(userService.getById(1001L)).thenReturn(userVO());

        mockMvc.perform(get("/api/users/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.username").value("zhangsan"))
                .andExpect(jsonPath("$.data.nicknameMasked").value("张*"))
                .andExpect(jsonPath("$.data.phoneMasked").value("138****0001"))
                .andExpect(jsonPath("$.data.emailMasked").value("z***@example.com"))
                .andExpect(content().string(not(containsString("13800000001"))))
                .andExpect(content().string(not(containsString("zhangsan@example.com"))));
    }

    @Test
    void pageBindsKeywordStatusAndSort() throws Exception {
        when(userService.page(any(UserQuery.class)))
                .thenReturn(PageResult.of(List.of(userVO()), 3, 1, 10));

        mockMvc.perform(get("/api/users")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("keyword", "张")
                        .param("status", "1")
                        .param("sortBy", "username")
                        .param("sortOrder", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(3))
                .andExpect(jsonPath("$.data.records[0].phoneMasked").value("138****0001"));

        ArgumentCaptor<UserQuery> captor = ArgumentCaptor.forClass(UserQuery.class);
        verify(userService).page(captor.capture());
        assertEquals("张", captor.getValue().getKeyword());
        assertEquals(1, captor.getValue().getStatus());
        assertEquals("username", captor.getValue().getSortBy());
        assertEquals("asc", captor.getValue().getSortOrder());
    }

    @Test
    void nonPositivePathIdReturns400() throws Exception {
        mockMvc.perform(get("/api/users/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("用户ID必须为正数")));
    }

    @Test
    void statusOutOfRangeReturns400() throws Exception {
        mockMvc.perform(get("/api/users").param("status", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("状态只能为 0 或 1")));
    }
}
