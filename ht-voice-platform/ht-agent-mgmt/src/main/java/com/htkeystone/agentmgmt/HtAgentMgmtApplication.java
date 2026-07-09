package com.htkeystone.agentmgmt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 智能体配置中心启动类。
 *
 * @author Xiaohu
 */
@SpringBootApplication
@MapperScan("com.htkeystone.agentmgmt.mapper")
public class HtAgentMgmtApplication {

    public static void main(String[] args) {
        SpringApplication.run(HtAgentMgmtApplication.class, args);
    }
}
