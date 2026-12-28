package com.microsoft.shop.cs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动类。Mapper 扫描见 {@code config.MybatisPlusConfig} 的 @MapperScan，
 * 避免 @WebMvcTest 切片启动时尝试创建 Mapper 而导致缺少 SqlSessionFactory。
 */
@SpringBootApplication
public class CsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CsApplication.class, args);
    }
}
