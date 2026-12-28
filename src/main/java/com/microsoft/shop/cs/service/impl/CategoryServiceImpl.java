package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.entity.Category;
import com.microsoft.shop.cs.domain.vo.CategoryVO;
import com.microsoft.shop.cs.mapper.CategoryMapper;
import com.microsoft.shop.cs.service.CategoryService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 分类服务实现：单表查出后在内存组装树，避免递归查库
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryVO> listTree() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderBy(true, true, Category::getSort)
                .orderBy(true, true, Category::getId);
        List<Category> categories = categoryMapper.selectList(wrapper);

        Map<Long, CategoryVO> voMap = new HashMap<>();
        for (Category category : categories) {
            voMap.put(category.getId(), CategoryVO.from(category));
        }
        List<CategoryVO> roots = new ArrayList<>();
        for (Category category : categories) {
            CategoryVO vo = voMap.get(category.getId());
            CategoryVO parent = voMap.get(category.getParentId());
            if (parent == null) {
                roots.add(vo);
            } else {
                parent.getChildren().add(vo);
            }
        }
        return roots;
    }

    @Override
    public CategoryVO getById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "分类不存在，id=" + id);
        }
        return CategoryVO.from(category);
    }
}
