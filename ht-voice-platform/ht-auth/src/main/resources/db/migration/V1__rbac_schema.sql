-- =============================================================================
-- ht-voice-agent RBAC 权限模型（单脚本：DDL + 索引 + 注释 + 初始化数据）
-- 表：sys_dept / sys_user / sys_role / sys_user_role / sys_user_dept / sys_menu / sys_role_menu
-- 默认账号：admin/admin123（超级管理员） operator/123456（催收专员）
-- 密码算法：BCrypt(cost=10)
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1. 部门表 sys_dept（树形组织结构）
-- -----------------------------------------------------------------------------
CREATE TABLE sys_dept (
    id          BIGSERIAL    PRIMARY KEY,
    tenant_id   VARCHAR(32)  NOT NULL DEFAULT 'default',
    parent_id   BIGINT       NOT NULL DEFAULT 0,
    ancestors   VARCHAR(512) NOT NULL DEFAULT '0',
    dept_name   VARCHAR(64)  NOT NULL,
    dept_code   VARCHAR(64),
    sort_order  INT          NOT NULL DEFAULT 0,
    leader      VARCHAR(64),
    phone       VARCHAR(20),
    email       VARCHAR(128),
    status      SMALLINT     NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remark      VARCHAR(512)
);

CREATE INDEX idx_sys_dept_tenant ON sys_dept (tenant_id);
CREATE INDEX idx_sys_dept_parent ON sys_dept (tenant_id, parent_id);

COMMENT ON TABLE sys_dept IS '组织部门（树形）';
COMMENT ON COLUMN sys_dept.parent_id IS '父部门 ID，根节点为 0';
COMMENT ON COLUMN sys_dept.ancestors IS '祖级列表，如 0,1,2';
COMMENT ON COLUMN sys_dept.status IS '1=正常 0=停用';

-- -----------------------------------------------------------------------------
-- 2. 用户表 sys_user
-- -----------------------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGSERIAL    PRIMARY KEY,
    tenant_id   VARCHAR(32)  NOT NULL DEFAULT 'default',
    username    VARCHAR(64)  NOT NULL,
    password    VARCHAR(128) NOT NULL,
    nickname    VARCHAR(64),
    email       VARCHAR(128),
    phone       VARCHAR(20),
    avatar      VARCHAR(256),
    gender      SMALLINT     NOT NULL DEFAULT 0,
    status      SMALLINT     NOT NULL DEFAULT 1,
    login_ip    VARCHAR(64),
    login_time  TIMESTAMP,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remark      VARCHAR(512)
);

CREATE UNIQUE INDEX uk_sys_user_tenant_username ON sys_user (tenant_id, username);
CREATE INDEX idx_sys_user_tenant_status ON sys_user (tenant_id, status);

COMMENT ON TABLE sys_user IS '系统用户';
COMMENT ON COLUMN sys_user.password IS 'BCrypt 加密密码';
COMMENT ON COLUMN sys_user.gender IS '0=未知 1=男 2=女';
COMMENT ON COLUMN sys_user.status IS '1=正常 0=停用';

-- -----------------------------------------------------------------------------
-- 3. 角色表 sys_role
-- -----------------------------------------------------------------------------
CREATE TABLE sys_role (
    id          BIGSERIAL    PRIMARY KEY,
    tenant_id   VARCHAR(32)  NOT NULL DEFAULT 'default',
    role_name   VARCHAR(64)  NOT NULL,
    role_key    VARCHAR(64)  NOT NULL,
    sort_order  INT          NOT NULL DEFAULT 0,
    data_scope  SMALLINT     NOT NULL DEFAULT 1,
    status      SMALLINT     NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remark      VARCHAR(512)
);

CREATE UNIQUE INDEX uk_sys_role_tenant_key ON sys_role (tenant_id, role_key);
CREATE INDEX idx_sys_role_tenant_status ON sys_role (tenant_id, status);

COMMENT ON TABLE sys_role IS '角色';
COMMENT ON COLUMN sys_role.role_key IS '角色标识，如 ROLE_ADMIN';
COMMENT ON COLUMN sys_role.data_scope IS '1=全部 2=本部门 3=本部门及以下 4=仅本人 5=自定义';

-- -----------------------------------------------------------------------------
-- 4. 菜单/权限表 sys_menu（目录 M / 菜单 C / 按钮 F）
-- -----------------------------------------------------------------------------
CREATE TABLE sys_menu (
    id          BIGSERIAL    PRIMARY KEY,
    tenant_id   VARCHAR(32)  NOT NULL DEFAULT 'default',
    parent_id   BIGINT       NOT NULL DEFAULT 0,
    menu_name   VARCHAR(64)  NOT NULL,
    menu_type   CHAR(1)      NOT NULL,
    path        VARCHAR(256),
    component   VARCHAR(256),
    perms       VARCHAR(128),
    icon        VARCHAR(64),
    sort_order  INT          NOT NULL DEFAULT 0,
    visible     SMALLINT     NOT NULL DEFAULT 1,
    status      SMALLINT     NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remark      VARCHAR(512)
);

CREATE INDEX idx_sys_menu_tenant ON sys_menu (tenant_id);
CREATE INDEX idx_sys_menu_parent ON sys_menu (tenant_id, parent_id);
CREATE INDEX idx_sys_menu_perms ON sys_menu (tenant_id, perms);

COMMENT ON TABLE sys_menu IS '菜单与权限点';
COMMENT ON COLUMN sys_menu.menu_type IS 'M=目录 C=菜单 F=按钮';
COMMENT ON COLUMN sys_menu.perms IS '权限标识，如 agent:list';
COMMENT ON COLUMN sys_menu.visible IS '1=显示 0=隐藏';

-- -----------------------------------------------------------------------------
-- 5. 用户-角色关联 sys_user_role
-- -----------------------------------------------------------------------------
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_sys_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_sys_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE
);

COMMENT ON TABLE sys_user_role IS '用户与角色多对多';

-- -----------------------------------------------------------------------------
-- 6. 用户-部门关联 sys_user_dept（支持一人多部门）
-- -----------------------------------------------------------------------------
CREATE TABLE sys_user_dept (
    user_id BIGINT NOT NULL,
    dept_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, dept_id),
    CONSTRAINT fk_sys_user_dept_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_sys_user_dept_dept FOREIGN KEY (dept_id) REFERENCES sys_dept (id) ON DELETE CASCADE
);

COMMENT ON TABLE sys_user_dept IS '用户与部门多对多';

-- -----------------------------------------------------------------------------
-- 7. 角色-菜单关联 sys_role_menu
-- -----------------------------------------------------------------------------
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id),
    CONSTRAINT fk_sys_role_menu_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE,
    CONSTRAINT fk_sys_role_menu_menu FOREIGN KEY (menu_id) REFERENCES sys_menu (id) ON DELETE CASCADE
);

COMMENT ON TABLE sys_role_menu IS '角色与菜单/权限多对多';

-- =============================================================================
-- 初始化数据
-- =============================================================================

-- 部门
INSERT INTO sys_dept (id, tenant_id, parent_id, ancestors, dept_name, dept_code, sort_order, leader, status, remark)
VALUES
    (1, 'default', 0, '0', '鸿泰鼎石', 'HT_ROOT', 0, '管理员', 1, '根部门'),
    (2, 'default', 1, '0,1', '成都运营作业中心', 'COLLECT_1', 1, '张主管', 1, '催收业务一部');

SELECT setval('sys_dept_id_seq', (SELECT MAX(id) FROM sys_dept));

-- 角色
INSERT INTO sys_role (id, tenant_id, role_name, role_key, sort_order, data_scope, status, remark)
VALUES
    (1, 'default', '超级管理员', 'ROLE_ADMIN', 1, 1, 1, '拥有全部菜单与数据权限'),
    (2, 'default', '催收专员', 'ROLE_OPERATOR', 2, 4, 1, '外呼与智能体操作权限');

SELECT setval('sys_role_id_seq', (SELECT MAX(id) FROM sys_role));

-- 用户（admin123 / 123456，BCrypt cost=10）
INSERT INTO sys_user (id, tenant_id, username, password, nickname, email, phone, gender, status, remark)
VALUES
    (1, 'default', 'admin', '$2b$10$AeKq0iyXepCro2j7/dkkY.I6TVY9rAkeQBA9b5CmXofDiAA.yU/Le', '管理员', 'admin@htvoice.local', '13800000001', 1, 1, '系统管理员'),
    (2, 'default', 'operator', '$2b$10$8JMS7Ji9328nusFVVw7WRe2WgUWR6tX3TWytA7BzJVJ7QvXrnO3E2', '催收专员', 'operator@htvoice.local', '13800000002', 1, 1, '一线催收坐席');

SELECT setval('sys_user_id_seq', (SELECT MAX(id) FROM sys_user));

-- 用户-角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2);

-- 用户-部门
INSERT INTO sys_user_dept (user_id, dept_id) VALUES (1, 1), (2, 2);

-- 菜单（对齐 web1.0 / ht-voice-web 侧边栏）
INSERT INTO sys_menu (id, tenant_id, parent_id, menu_name, menu_type, path, component, perms, icon, sort_order, visible, status)
VALUES
    -- 一级目录
    (100, 'default', 0, '呼叫中心', 'M', NULL, NULL, NULL, 'PhoneFilled', 1, 1, 1),
    (200, 'default', 0, '统计看板', 'M', NULL, NULL, NULL, 'DataBoard', 2, 1, 1),
    (300, 'default', 0, 'AI机器人中心', 'M', NULL, NULL, NULL, 'Mic', 3, 1, 1),
    (400, 'default', 0, '智能体中心', 'M', NULL, NULL, NULL, 'Cpu', 4, 1, 1),
    (500, 'default', 0, 'AI对话管理', 'M', NULL, NULL, NULL, 'Share', 5, 1, 1),
    (600, 'default', 0, '智能获客', 'M', NULL, NULL, NULL, 'Search', 6, 1, 1),
    (900, 'default', 0, '系统管理', 'M', NULL, NULL, NULL, 'Setting', 99, 1, 1),

    -- 呼叫中心
    (101, 'default', 100, 'AI呼叫', 'C', '/campaigns/outbound', 'campaigns/OutboundView', 'campaign:outbound:view', 'PhoneFilled', 1, 1, 1),
    (102, 'default', 100, '推转', 'C', '/call/transfer', 'call/TransferView', 'call:transfer:view', 'Sort', 2, 1, 1),
    (103, 'default', 100, '黑名单', 'C', '/call/blacklist', 'call/BlacklistView', 'call:blacklist:view', 'WarningFilled', 3, 1, 1),
    (104, 'default', 100, '呼叫设置', 'C', '/call/settings', 'call/SettingsView', 'call:settings:view', 'Setting', 4, 1, 1),

    -- 统计看板
    (201, 'default', 200, '呼叫整体', 'C', '/stats/overview', 'stats/OverviewView', 'stats:overview:view', 'DataBoard', 1, 1, 1),
    (202, 'default', 200, '呼叫趋势', 'C', '/stats/trend', 'stats/TrendView', 'stats:trend:view', 'TrendCharts', 2, 1, 1),
    (203, 'default', 200, '通话情况', 'C', '/stats/calls', 'stats/CallsView', 'stats:calls:view', 'Phone', 3, 1, 1),
    (204, 'default', 200, '通话数据', 'C', '/stats/data', 'stats/DataView', 'stats:data:view', 'Document', 4, 1, 1),
    (205, 'default', 200, '客户意向', 'C', '/stats/intent', 'stats/IntentView', 'stats:intent:view', 'Star', 5, 1, 1),

    -- AI机器人中心
    (301, 'default', 300, 'AI语音机器人', 'C', '/robot/voice', 'robot/VoiceView', 'robot:voice:view', 'Mic', 1, 1, 1),
    (302, 'default', 300, '意向标签库', 'C', '/tags/library', 'tags/LibraryView', 'tags:library:view', 'CollectionTag', 2, 1, 1),
    (303, 'default', 300, '案例音频', 'C', '/robot/audio-samples', 'robot/AudioSamplesView', 'robot:audio:view', 'Headset', 3, 1, 1),
    (304, 'default', 300, 'AI模型市场', 'C', '/robot/model-market', 'robot/ModelMarketView', 'robot:market:view', 'Shop', 4, 1, 1),

    -- 智能体中心
    (401, 'default', 400, '大模型语音智能体', 'C', '/agents', 'agents/AgentListView', 'agent:list', 'Cpu', 1, 1, 1),
    (402, 'default', 400, '业务智能体', 'C', '/business-agents', 'business-agents/BusinessAgentListView', 'business-agent:list', 'Cpu', 1, 1, 1),
    (403, 'default', 400, '提示词管理', 'C', '/agents/prompts', 'agents/PromptsView', 'agent:prompt:view', 'EditPen', 2, 1, 1),
    (404, 'default', 400, '知识中心', 'C', '/knowledge', 'knowledge/KnowledgeView', 'knowledge:view', 'Reading', 3, 1, 1),
    (411, 'default', 401, '创建智能体', 'F', NULL, NULL, 'agent:create', NULL, 1, 1, 1),
    (412, 'default', 401, '编辑智能体', 'F', NULL, NULL, 'agent:update', NULL, 2, 1, 1),
    (413, 'default', 401, '删除智能体', 'F', NULL, NULL, 'agent:delete', NULL, 3, 1, 1),
    

    -- AI对话管理
    (501, 'default', 500, 'AI对话设计', 'C', '/dialogue/design', 'dialogue/DesignView', 'dialogue:design:view', 'Share', 1, 1, 1),
    (502, 'default', 500, '流程设计', 'C', '/dialogue/flow', 'dialogue/FlowView', 'dialogue:flow:view', 'Connection', 2, 1, 1),
    (503, 'default', 500, '意向标签', 'C', '/tags/intent', 'tags/IntentView', 'tags:intent:view', 'PriceTag', 3, 1, 1),

    -- 智能获客
    (601, 'default', 600, '数据公海', 'C', '/contact/public-sea', 'contact/PublicSeaView', 'contact:sea:view', 'Search', 1, 1, 1),

    -- 系统管理
    (901, 'default', 900, '用户管理', 'C', '/system/users', 'system/UsersView', 'system:user:list', 'User', 1, 1, 1),
    (902, 'default', 900, '角色管理', 'C', '/system/roles', 'system/RolesView', 'system:role:list', 'UserFilled', 2, 1, 1),
    (903, 'default', 900, '菜单管理', 'C', '/system/menus', 'system/MenusView', 'system:menu:list', 'Menu', 3, 1, 1),
    (904, 'default', 900, '部门管理', 'C', '/system/depts', 'system/DeptsView', 'system:dept:list', 'OfficeBuilding', 4, 1, 1);

SELECT setval('sys_menu_id_seq', (SELECT MAX(id) FROM sys_menu));

-- 角色-菜单：管理员全部菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE tenant_id = 'default';

-- 角色-菜单：催收专员（外呼 + 智能体 + 对话 + 公海，无系统管理）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, id FROM sys_menu
WHERE tenant_id = 'default'
  AND id IN (
    100, 101, 102, 103, 104,
    300, 301, 302,
    400, 401, 411, 412,
    403,
    500, 501, 502, 503,
    600, 601
  );
