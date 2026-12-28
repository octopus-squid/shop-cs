package com.microsoft.shop.cs.service;

import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.domain.dto.UserQuery;
import com.microsoft.shop.cs.domain.vo.UserVO;

/**
 * 用户服务
 */
public interface UserService {

    /** 按 ID 查询用户（脱敏 VO） */
    UserVO getById(Long id);

    /** 复杂条件分页查询用户（脱敏 VO） */
    PageResult<UserVO> page(UserQuery query);
}
