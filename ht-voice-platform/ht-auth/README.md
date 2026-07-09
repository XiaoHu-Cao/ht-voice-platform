# ht-auth — RBAC 认证授权

认证中心：用户登录、JWT 签发、RBAC 菜单与权限查询。

## RBAC 模型

```
sys_user ──N:N── sys_role ──N:N── sys_menu (perms)
    │
    └──N:N── sys_dept
```

| 表 | 说明 |
|----|------|
| `sys_user` | 用户账号（BCrypt 密码） |
| `sys_dept` | 部门树（parent_id + ancestors） |
| `sys_role` | 角色（role_key、data_scope 数据权限） |
| `sys_menu` | 菜单/按钮（M 目录 / C 菜单 / F 按钮，perms 权限标识） |
| `sys_user_role` | 用户 ↔ 角色 |
| `sys_user_dept` | 用户 ↔ 部门（支持一人多部门） |
| `sys_role_menu` | 角色 ↔ 菜单/权限 |

**完整 DDL + 种子数据（单文件）：**

`src/main/resources/db/migration/V1__rbac_schema.sql`

## 默认账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | ROLE_ADMIN | 全部菜单 + 系统管理 |
| operator | 123456 | ROLE_OPERATOR | 外呼/智能体/对话/公海 |

## 启动

```bash
# 本机 PostgreSQL：见 docs/LOCAL_DEV.md（无需 Docker）
cd ht-voice-platform
mvn -pl ht-auth spring-boot:run
```

- 端口：**8081**
- Knife4j：http://localhost:8081/doc.html

## API

| 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|
| POST | `/api/v1/auth/login` | 否 | 登录，返回 JWT |
| POST | `/api/v1/auth/logout` | Bearer | 退出（客户端删 Token） |
| GET | `/api/v1/auth/me` | Bearer | 当前用户 + 角色 + 权限 |
| GET | `/api/v1/auth/menus` | Bearer | 路由菜单树 |
| GET | `/api/v1/auth/permissions` | Bearer | 权限标识列表 |

请求头：`X-Tenant-Id`（可选，默认 `default`）

### 登录示例

```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

响应：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "accessToken": "eyJ...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "userId": 1,
      "username": "admin",
      "roles": ["ROLE_ADMIN"],
      "permissions": ["agent:list", "..."]
    }
  }
}
```

## 数据权限 data_scope

| 值 | 含义 |
|----|------|
| 1 | 全部数据 |
| 2 | 本部门 |
| 3 | 本部门及以下 |
| 4 | 仅本人 |
| 5 | 自定义 |

P0 已实现登录与菜单/权限查询；业务 API 的数据权限过滤在后续各服务接入。
