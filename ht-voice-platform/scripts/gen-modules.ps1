$modules = @(
  @{ id='ht-gateway'; port=8080; pkg='gateway'; app='HtGatewayApplication'; api=''; desc='API Gateway'; extra='gateway' },
  @{ id='ht-auth'; port=8081; pkg='auth'; app='HtAuthApplication'; api='/api/v1/auth'; desc='Auth' },
  @{ id='ht-agent-mgmt'; port=8082; pkg='agentmgmt'; app='HtAgentMgmtApplication'; api='/api/v1/agents'; desc='Agent Mgmt' },
  @{ id='ht-campaign'; port=8083; pkg='campaign'; app='HtCampaignApplication'; api='/api/v1/campaigns'; desc='Campaign' },
  @{ id='ht-contact'; port=8084; pkg='contact'; app='HtContactApplication'; api='/api/v1/contacts'; desc='Contact' },
  @{ id='ht-compliance'; port=8085; pkg='compliance'; app='HtComplianceApplication'; api='/api/v1/compliance'; desc='Compliance' },
  @{ id='ht-call-control'; port=8086; pkg='callcontrol'; app='HtCallControlApplication'; api='/api/v1/calls'; desc='Call Control' },
  @{ id='ht-media-bridge'; port=8087; pkg='mediabridge'; app='HtMediaBridgeApplication'; api='/api/v1/media'; desc='Media Bridge' },
  @{ id='ht-telephony'; port=8088; pkg='telephony'; app='HtTelephonyApplication'; api='/api/v1/telephony'; desc='Telephony' },
  @{ id='ht-workflow'; port=8089; pkg='workflow'; app='HtWorkflowApplication'; api='/api/v1/workflows'; desc='Workflow' },
  @{ id='ht-quality'; port=8090; pkg='quality'; app='HtQualityApplication'; api='/api/v1/quality'; desc='Quality' },
  @{ id='ht-integration'; port=8091; pkg='integration'; app='HtIntegrationApplication'; api='/open/api'; desc='Integration' },
  @{ id='ht-notify'; port=8092; pkg='notify'; app='HtNotifyApplication'; api='/api/v1/notify'; desc='Notify' }
)

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

foreach ($m in $modules) {
  $base = Join-Path $root $m.id
  $javaDir = Join-Path $base "src/main/java/com/htvoice/$($m.pkg)"
  $resDir = Join-Path $base "src/main/resources"
  New-Item -ItemType Directory -Force -Path $javaDir, (Join-Path $javaDir "controller"), $resDir | Out-Null

  $extraDeps = ""
  if ($m.extra -eq 'gateway') {
    $extraDeps = "`n        <dependency>`n            <groupId>org.springframework.cloud</groupId>`n            <artifactId>spring-cloud-starter-gateway</artifactId>`n        </dependency>"
  }

  @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.htkeystone</groupId>
        <artifactId>ht-voice-platform</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    <artifactId>$($m.id)</artifactId>
    <name>$($m.id)</name>
    <description>$($m.desc)</description>
    <dependencies>
        <dependency>
            <groupId>com.htkeystone</groupId>
            <artifactId>ht-common</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>com.github.xiaoymin</groupId>
            <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>$extraDeps
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
"@ | Set-Content -Path (Join-Path $base "pom.xml") -Encoding UTF8

  @"
/**
 * @author Xiaohu
 */
package com.htkeystone.$($m.pkg);

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class $($m.app) {

    public static void main(String[] args) {
        SpringApplication.run($($m.app).class, args);
    }
}
"@ | Set-Content -Path (Join-Path $javaDir "$($m.app).java") -Encoding UTF8

  $mapping = if ($m.api) { "`n@RequestMapping(`"$($m.api)`")" } else { "" }
  $healthPath = if ($m.api) { "health" } else { "api/health" }

  @"
package com.htkeystone.$($m.pkg).controller;

import com.htkeystone.common.web.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 服务健康检查。
 *
 * @author Xiaohu
 */
@RestController$mapping
public class HealthController {

    @GetMapping("/$healthPath")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.ok(Map.of(
                "service", "$($m.id)",
                "status", "UP"
        ));
    }
}
"@ | Set-Content -Path (Join-Path $javaDir "controller/HealthController.java") -Encoding UTF8

  @"
server:
  port: $($m.port)

spring:
  application:
    name: $($m.id)

management:
  endpoints:
    web:
      exposure:
        include: health,info
"@ | Set-Content -Path (Join-Path $resDir "application.yml") -Encoding UTF8
}

Write-Host "Generated $($modules.Count) modules"
