# ht-agent-mgmt

智能体配置中心：CRUD、版本管理、PostgreSQL 持久化。

## API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/agents` | 分页列表（`type`/`status`/`name`/`page`/`size`） |
| GET | `/api/v1/agents/{id}` | 详情 |
| POST | `/api/v1/agents` | 创建 |
| PUT | `/api/v1/agents/{id}` | 更新（version +1） |
| DELETE | `/api/v1/agents/{id}` | 软删除（DEPRECATED） |

请求头：`X-Tenant-Id`（可选，默认 `default`）

## 启动

```bash
# 1. 本机 PostgreSQL（见 docs/LOCAL_DEV.md）；ht-auth 需先启动以共享同一库
# 2. 启动服务
mvn -pl ht-agent-mgmt spring-boot:run
```

Swagger：http://localhost:8082/doc.html（Knife4j）

OpenAPI JSON：http://localhost:8082/v3/api-docs

## 数据库

Flyway 迁移：`src/main/resources/db/migration/`

- `V1__create_agent_config.sql` — 表结构
- `V2__seed_demo_agent.sql` — 演示数据 `agent-demo-001`
