# ht-voice-platform

Java Spring Boot 微服务 monorepo。

## 模块

| 模块 | 端口 | 说明 |
|------|------|------|
| ht-gateway | 8080 | API 网关 |
| ht-auth | 8081 | 认证 |
| ht-agent-mgmt | 8082 | 智能体配置 |
| ht-campaign | 8083 | 外呼任务 |
| ht-contact | 8084 | 客户/案件 |
| ht-compliance | 8085 | 合规 |
| ht-call-control | 8086 | 呼叫控制 |
| ht-media-bridge | 8087 | 媒体桥接 |
| ht-telephony | 8088 | SIP/线路 |
| ht-workflow | 8089 | 工作流 |
| ht-quality | 8090 | 质检 |
| ht-integration | 8091 | Open API |
| ht-notify | 8092 | 通知 |

## 构建

要求：**JDK 21**、Maven 3.9+

```bash
mvn clean install -DskipTests
```

## 启动单个服务

```bash
mvn -pl ht-agent-mgmt spring-boot:run
mvn -pl ht-gateway spring-boot:run
```

## P0 API 占位

- `GET /api/v1/agents` — 智能体列表
- `POST /api/v1/campaigns/tasks` — 创建外呼任务
- `POST /api/v1/compliance/pre-dial/check` — 拨号前合规
- `POST /api/v1/calls/dial` — 发起呼叫
- `GET /api/v1/contacts/cases/{id}/debt` — 查欠款（Tool 回调）
