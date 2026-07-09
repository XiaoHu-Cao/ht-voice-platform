package com.htkeystone.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 认证授权服务启动类。
 *
 * @author Xiaohu
 */
@SpringBootApplication
@MapperScan("com.htkeystone.auth.mapper")
public class HtAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(HtAuthApplication.class, args);
    }
}
