package com.microsoft.shop.cs.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.microsoft.shop.cs.domain.vo.CategoryVO;
import com.microsoft.shop.cs.service.CategoryService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 分类接口 MockMvc 单元测试：树形 JSON 输出与路径参数校验
 */
@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void treeReturnsNestedChildren() throws Exception {
        CategoryVO root = new CategoryVO();
        root.setId(1L);
        root.setName("数码电子");
        root.setParentId(0L);
        root.setSort(1);
        root.setStatus(1);
        CategoryVO child = new CategoryVO();
        child.setId(4L);
        child.setName("笔记本电脑");
        child.setParentId(1L);
        child.setSort(1);
        child.setStatus(1);
        root.getChildren().add(child);
        when(categoryService.listTree()).thenReturn(List.of(root));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].name").value("数码电子"))
                .andExpect(jsonPath("$.data[0].children[0].name").value("笔记本电脑"));
    }

    @Test
    void nonNumericIdReturns400() throws Exception {
        mockMvc.perform(get("/api/categories/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
}
