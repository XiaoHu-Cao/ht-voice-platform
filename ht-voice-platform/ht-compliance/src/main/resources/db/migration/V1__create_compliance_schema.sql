-- ============================================================
-- ht-compliance 模块数据库迁移脚本
-- 版本：V1
-- 说明：创建合规规则、黑名单、呼叫频次限制三张核心表
-- 作者：Xiaohu
-- ============================================================

-- -----------------------------------------------------------
-- 1. 合规规则表 compliance_rules
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS compliance_rules (
    id          BIGSERIAL       PRIMARY KEY,
    tenant_id   VARCHAR(64)     NOT NULL,
    rule_type   VARCHAR(64)     NOT NULL,
    rule_config JSONB           NOT NULL DEFAULT '{}'::jsonb,
    is_enabled  BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE  compliance_rules              IS '合规规则表：存储各租户的合规校验规则配置';
COMMENT ON COLUMN compliance_rules.id           IS '自增主键';
COMMENT ON COLUMN compliance_rules.tenant_id    IS '租户 ID，多租户隔离';
COMMENT ON COLUMN compliance_rules.rule_type    IS '规则类型，如 TIME_RESTRICT（禁呼时段）、FREQUENCY（频次）、BLACKLIST（黑名单）等';
COMMENT ON COLUMN compliance_rules.rule_config  IS '规则配置，JSONB 格式，不同类型对应不同结构';
COMMENT ON COLUMN compliance_rules.is_enabled   IS '是否启用：true=启用，false=停用';
COMMENT ON COLUMN compliance_rules.created_at   IS '记录创建时间';
COMMENT ON COLUMN compliance_rules.updated_at   IS '记录最后更新时间';

-- 索引：按租户 + 规则类型查询
CREATE INDEX idx_compliance_rules_tenant_type ON compliance_rules (tenant_id, rule_type);
-- 索引：按启用状态过滤
CREATE INDEX idx_compliance_rules_enabled   ON compliance_rules (is_enabled);

-- -----------------------------------------------------------
-- 2. 黑名单表 blacklist
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS blacklist (
    id          BIGSERIAL       PRIMARY KEY,
    tenant_id   VARCHAR(64)     NOT NULL,
    phone       VARCHAR(32)     NOT NULL,
    reason      VARCHAR(512)    NOT NULL DEFAULT '',
    added_by    VARCHAR(128)    NOT NULL DEFAULT '',
    added_at    TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    expires_at  TIMESTAMPTZ
);

COMMENT ON TABLE  blacklist             IS '黑名单表：存储禁止外呼的号码';
COMMENT ON COLUMN blacklist.id          IS '自增主键';
COMMENT ON COLUMN blacklist.tenant_id   IS '租户 ID，多租户隔离';
COMMENT ON COLUMN blacklist.phone       IS '被叫号码（手机号/座机号）';
COMMENT ON COLUMN blacklist.reason      IS '加入黑名单原因';
COMMENT ON COLUMN blacklist.added_by    IS '添加人账号或系统标识';
COMMENT ON COLUMN blacklist.added_at    IS '添加时间';
COMMENT ON COLUMN blacklist.expires_at  IS '过期时间，NULL 表示永久有效';

-- 索引：按租户 + 号码精确匹配（拨号前校验核心查询）
CREATE UNIQUE INDEX uk_blacklist_tenant_phone ON blacklist (tenant_id, phone);
-- 索引：按过期时间清理
CREATE INDEX idx_blacklist_expires_at       ON blacklist (expires_at);

-- -----------------------------------------------------------
-- 3. 呼叫频次限制表 call_frequency_limits
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS call_frequency_limits (
    id                    BIGSERIAL       PRIMARY KEY,
    tenant_id             VARCHAR(64)     NOT NULL,
    max_calls_per_day     INTEGER         NOT NULL DEFAULT 10,
    max_calls_per_week    INTEGER         NOT NULL DEFAULT 50,
    cooling_period_hours  INTEGER         NOT NULL DEFAULT 24,
    created_at            TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE  call_frequency_limits                         IS '呼叫频次限制表：控制每个租户对同一号码的呼叫频率上限';
COMMENT ON COLUMN call_frequency_limits.id                      IS '自增主键';
COMMENT ON COLUMN call_frequency_limits.tenant_id               IS '租户 ID，多租户隔离';
COMMENT ON COLUMN call_frequency_limits.max_calls_per_day       IS '每日最大呼叫次数（同一被叫号码）';
COMMENT ON COLUMN call_frequency_limits.max_calls_per_week      IS '每周最大呼叫次数（同一被叫号码）';
COMMENT ON COLUMN call_frequency_limits.cooling_period_hours    IS '冷却时间（小时），上次挂断后多久才可再次拨打';
COMMENT ON COLUMN call_frequency_limits.created_at              IS '记录创建时间';
COMMENT ON COLUMN call_frequency_limits.updated_at              IS '记录最后更新时间';

-- 索引：按租户唯一（一个租户一条频次规则）
CREATE UNIQUE INDEX uk_call_frequency_limits_tenant ON call_frequency_limits (tenant_id);
