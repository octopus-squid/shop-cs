package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.entity.Category;
import com.microsoft.shop.cs.domain.vo.CategoryVO;
import com.microsoft.shop.cs.mapper.CategoryMapper;
import com.microsoft.shop.cs.service.impl.CategoryServiceImpl;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 分类服务单元测试：树形组装与不存在 404
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryMapper categoryMapper;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryServiceImpl(categoryMapper);
    }

    private Category category(Long id, String name, Long parentId, Integer sort) {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        c.setParentId(parentId);
        c.setSort(sort);
        c.setStatus(1);
        return c;
    }

    @Test
    @SuppressWarnings("unchecked")
    void listTreeBuildsParentChildrenRelation() {
        when(categoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                category(1L, "数码电子", 0L, 1),
                category(2L, "办公外设", 0L, 2),
                category(4L, "笔记本电脑", 1L, 1),
                category(5L, "鼠标键盘", 1L, 2)));

        List<CategoryVO> tree = categoryService.listTree();

        assertEquals(2, tree.size());
        CategoryVO digital = tree.get(0);
        assertEquals("数码电子", digital.getName());
        assertEquals(2, digital.getChildren().size());
        assertEquals("鼠标键盘", digital.getChildren().get(1).getName());
        assertEquals("办公外设", tree.get(1).getName());
        assertTrue(tree.get(1).getChildren().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void orphanNodeTreatedAsRoot() {
        when(categoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                category(9L, "孤立分类", 888L, 1)));
        List<CategoryVO> tree = categoryService.listTree();
        assertEquals(1, tree.size());
        assertEquals("孤立分类", tree.get(0).getName());
    }

    @Test
    void getByIdNotFoundThrows404() {
        when(categoryMapper.selectById(123L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> categoryService.getById(123L));
        assertEquals(ResultCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void getByIdReturnsVo() {
        when(categoryMapper.selectById(4L)).thenReturn(category(4L, "笔记本电脑", 1L, 1));
        assertEquals("笔记本电脑", categoryService.getById(4L).getName());
    }
}
