package com.microsoft.shop.cs.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc 接口文档配置（Swagger UI：/swagger-ui.html，OpenAPI JSON：/v3/api-docs）
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("B2C 商城智能客服原型 API")
                        .version("2.0.0")
                        .description("""
                                提供商品、分类、用户、订单、售后、FAQ 与智能问答接口，统一分页排序与错误码。
                                - 统一返回体 Result<T>：code=0 成功；400 参数错误 / 401 未授权(预留) / 403 禁止访问(预留) / 404 资源不存在 / 405 方法不支持 / 500 系统内部错误
                                - 统一分页响应 PageResult<T>：records、total、pageNum、pageSize、totalPages
                                - 通用分页参数：pageNum(≥1)、pageSize(1~100)、sortBy(各接口白名单)、sortOrder(asc/desc)
                                - 原型阶段无鉴权：订单与用户敏感字段已由 VO 脱敏，接口不直接返回数据库实体
                                """)
                        .contact(new Contact().name("shop-cs 教学项目")))
                .servers(List.of(new Server().url("http://localhost:8081").description("本地开发环境")))
                .tags(List.of(
                        new Tag().name("商品").description("商品列表/详情查询（复杂条件、分页、排序）"),
                        new Tag().name("分类").description("商品分类树查询"),
                        new Tag().name("用户").description("用户信息查询（脱敏 VO）"),
                        new Tag().name("订单").description("订单列表/详情查询（脱敏 VO）"),
                        new Tag().name("售后").description("售后申请与进度查询"),
                        new Tag().name("FAQ").description("FAQ 关键词检索"),
                        new Tag().name("客服问答").description("意图识别与三分支智能问答")
                ));
    }
}
