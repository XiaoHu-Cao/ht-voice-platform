package com.htkeystone.compliance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 合规引擎服务启动类。
 * <p>
 * 提供拨号前合规检查（禁呼时段、频次限制、黑名单）、通话中检测及规则管理能力。
 * 端口：8085，数据库：voice（PostgreSQL）。
 *
 * @author Xiaohu
 */
@SpringBootApplication
public class HtComplianceApplication {

    public static void main(String[] args) {
        SpringApplication.run(HtComplianceApplication.class, args);
    }
}
