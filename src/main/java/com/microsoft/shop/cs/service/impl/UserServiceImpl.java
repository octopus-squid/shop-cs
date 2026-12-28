package com.microsoft.shop.cs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.UserQuery;
import com.microsoft.shop.cs.domain.entity.User;
import com.microsoft.shop.cs.domain.vo.UserVO;
import com.microsoft.shop.cs.mapper.UserMapper;
import com.microsoft.shop.cs.service.UserService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现：敏感字段统一经 UserVO 脱敏
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserVO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在，id=" + id);
        }
        return UserVO.from(user);
    }

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        query.validateSort("id", "username", "createTime");

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        boolean hasKeyword = query.getKeyword() != null && !query.getKeyword().isBlank();
        wrapper.and(hasKeyword, w -> w.like(User::getUsername, query.getKeyword())
                        .or().like(User::getNickname, query.getKeyword()))
                .eq(query.getStatus() != null, User::getStatus, query.getStatus());

        boolean asc = query.isAsc();
        switch (query.resolvedSortBy()) {
            case "id" -> wrapper.orderBy(true, asc, User::getId);
            case "username" -> wrapper.orderBy(true, asc, User::getUsername);
            default -> wrapper.orderBy(true, asc, User::getCreateTime);
        }
        if (!"id".equals(query.resolvedSortBy())) {
            wrapper.orderBy(true, true, User::getId);
        }

        Page<User> page = new Page<>(query.getPageNum(), query.getPageSize());
        userMapper.selectPage(page, wrapper);
        List<UserVO> records = page.getRecords().stream()
                .map(UserVO::from)
                .collect(Collectors.toList());
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }
}
