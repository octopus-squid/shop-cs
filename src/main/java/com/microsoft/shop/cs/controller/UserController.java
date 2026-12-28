package com.microsoft.shop.cs.controller;

import com.microsoft.shop.cs.common.PageResult;
import com.microsoft.shop.cs.common.Result;
import com.microsoft.shop.cs.domain.dto.UserQuery;
import com.microsoft.shop.cs.domain.vo.UserVO;
import com.microsoft.shop.cs.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户信息查询接口
 *
 * 注意：原型阶段无鉴权，正式环境需登录态并限制只能查询本人信息。
 */
@Validated
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户", description = "用户列表/详情查询（昵称/手机号/邮箱脱敏输出）")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "用户复杂条件分页列表",
            description = "支持登录名/昵称关键字模糊、状态筛选；sortBy 可选 id/username/createTime")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功（业务码 0）"),
            @ApiResponse(responseCode = "400", description = "分页/排序参数不合法（业务码 400）")
    })
    public Result<PageResult<UserVO>> page(@Valid UserQuery query) {
        return Result.ok(userService.page(query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "按 ID 查询用户信息", description = "返回脱敏 UserVO")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "404", description = "用户不存在（业务码 404）")
    })
    public Result<UserVO> getById(@PathVariable @Positive(message = "用户ID必须为正数") Long id) {
        return Result.ok(userService.getById(id));
    }
}
