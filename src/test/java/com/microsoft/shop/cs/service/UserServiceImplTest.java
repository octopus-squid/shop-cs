package com.microsoft.shop.cs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.microsoft.shop.cs.common.BusinessException;
import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.ResultCode;
import com.microsoft.shop.cs.domain.dto.UserQuery;
import com.microsoft.shop.cs.domain.entity.User;
import com.microsoft.shop.cs.domain.vo.UserVO;
import com.microsoft.shop.cs.mapper.UserMapper;
import com.microsoft.shop.cs.service.impl.UserServiceImpl;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 用户服务单元测试：脱敏输出、分页、排序白名单、404
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userMapper);
    }

    private User user() {
        User u = new User();
        u.setId(1001L);
        u.setUsername("zhangsan");
        u.setNickname("张三");
        u.setPhone("13800000001");
        u.setEmail("zhangsan@example.com");
        u.setStatus(1);
        return u;
    }

    @Test
    void getByIdMasksSensitiveFields() {
        when(userMapper.selectById(1001L)).thenReturn(user());
        UserVO vo = userService.getById(1001L);
        assertEquals("zhangsan", vo.getUsername());
        assertEquals("张*", vo.getNicknameMasked());
        assertEquals("138****0001", vo.getPhoneMasked());
        assertEquals("z***@example.com", vo.getEmailMasked());
    }

    @Test
    void getByIdNotFoundThrows404() {
        when(userMapper.selectById(999L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class, () -> userService.getById(999L));
        assertEquals(ResultCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void pageReturnsMaskedVos() {
        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenAnswer(inv -> {
            Page<User> page = inv.getArgument(0);
            page.setRecords(List.of(user()));
            page.setTotal(3);
            return page;
        });
        UserQuery query = new UserQuery();
        query.setKeyword("张");
        query.setStatus(1);
        query.setSortBy("username");
        query.setSortOrder("asc");

        PageResult<UserVO> result = userService.page(query);
        assertEquals(3, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("138****0001", result.getRecords().get(0).getPhoneMasked());
        assertEquals("z***@example.com", result.getRecords().get(0).getEmailMasked());
    }

    @Test
    void pageRejectsSortFieldOutsideWhitelist() {
        UserQuery query = new UserQuery();
        query.setSortBy("password");
        BusinessException ex = assertThrows(BusinessException.class, () -> userService.page(query));
        assertEquals(ResultCode.PARAM_ERROR.getCode(), ex.getCode());
    }
}
