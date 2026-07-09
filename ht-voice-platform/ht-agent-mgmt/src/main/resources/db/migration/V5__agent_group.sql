/**
 * 智能体分组功能。
 * 新建 agent_group 表；为 agent_config 增加 group_id 外键关联。
 * 默认分组在 seed 数据中插入；未指定分组的智能体统一归入默认分组。
 */

-- ============================================================
-- agent_group 表：租户级智能体分组
-- ============================================================
CREATE TABLE agent_group (
    id          VARCHAR(32)  PRIMARY KEY,
    tenant_id   VARCHAR(32)  NOT NULL,
    name        VARCHAR(64)  NOT NULL,
    sort_order  INT          NOT NULL DEFAULT 0,
    is_default  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_agent_group_tenant ON agent_group (tenant_id);

COMMENT ON TABLE agent_group IS '智能体分组，租户维度管理';
COMMENT ON COLUMN agent_group.id IS '分组主键（UUID 去横线）';
COMMENT ON COLUMN agent_group.tenant_id IS '租户 ID';
COMMENT ON COLUMN agent_group.name IS '分组名称，最长 64 字符';
COMMENT ON COLUMN agent_group.sort_order IS '排序序号，越小越靠前';
COMMENT ON COLUMN agent_group.is_default IS '是否为默认分组，每租户有且仅一个';
COMMENT ON COLUMN agent_group.created_at IS '创建时间';
COMMENT ON COLUMN agent_group.updated_at IS '更新时间';

-- ============================================================
-- agent_config 增加 group_id 列
-- ============================================================
ALTER TABLE agent_config ADD COLUMN group_id VARCHAR(32);

COMMENT ON COLUMN agent_config.group_id IS '所属分组 ID，为空时归入默认分组';

CREATE INDEX idx_agent_config_group ON agent_config (tenant_id, group_id);

-- ============================================================
-- Seed：为 default 租户创建默认分组
-- ============================================================
INSERT INTO agent_group (id, tenant_id, name, sort_order, is_default, created_at, updated_at)
VALUES ('default', 'default', '默认分组', 0, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 将已有智能体全部归入默认分组
UPDATE agent_config SET group_id = 'default' WHERE group_id IS NULL;
