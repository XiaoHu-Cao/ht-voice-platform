-- ============================================================
-- 外呼任务（Campaign）相关表
-- @author Xiaohu
-- ============================================================

-- 外呼任务主表
CREATE TABLE campaigns (
    id               VARCHAR(32)  PRIMARY KEY,
    tenant_id        VARCHAR(32)  NOT NULL,
    name             VARCHAR(128) NOT NULL,
    agent_id         VARCHAR(32),
    status           VARCHAR(16)  NOT NULL DEFAULT 'CREATED',
    concurrency      INT          NOT NULL DEFAULT 10,
    retry_count      INT          NOT NULL DEFAULT 3,
    time_range_start TIME,
    time_range_end   TIME,
    total_cases      INT          NOT NULL DEFAULT 0,
    completed_cases  INT          NOT NULL DEFAULT 0,
    success_cases    INT          NOT NULL DEFAULT 0,
    created_by       VARCHAR(64),
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 任务-案件关联表
CREATE TABLE campaign_cases (
    id              VARCHAR(32)  PRIMARY KEY,
    tenant_id       VARCHAR(32)  NOT NULL,
    campaign_id     VARCHAR(32)  NOT NULL,
    case_id         VARCHAR(32)  NOT NULL,
    status          VARCHAR(16)  NOT NULL DEFAULT 'PENDING',
    call_count      INT          NOT NULL DEFAULT 0,
    last_call_time  TIMESTAMP,
    result          VARCHAR(64),
    next_retry_time TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- 索引
-- ============================================================
CREATE INDEX idx_campaigns_tenant        ON campaigns (tenant_id);
CREATE INDEX idx_campaigns_tenant_status ON campaigns (tenant_id, status);
CREATE INDEX idx_campaign_cases_tenant   ON campaign_cases (tenant_id);
CREATE INDEX idx_campaign_cases_campaign ON campaign_cases (campaign_id);
CREATE INDEX idx_campaign_cases_status   ON campaign_cases (campaign_id, status);

-- ============================================================
-- 表注释
-- ============================================================
COMMENT ON TABLE campaigns       IS '外呼任务：定义一次批量外呼活动的配置与统计';
COMMENT ON TABLE campaign_cases  IS '任务案件关联：记录每个任务下待外呼的案件及执行状态';

-- campaigns 字段注释
COMMENT ON COLUMN campaigns.id              IS '任务主键（UUID 去横线）';
COMMENT ON COLUMN campaigns.tenant_id       IS '租户 ID';
COMMENT ON COLUMN campaigns.name            IS '任务名称';
COMMENT ON COLUMN campaigns.agent_id        IS '关联智能体 ID（agent_config.id）';
COMMENT ON COLUMN campaigns.status          IS '任务状态：CREATED / RUNNING / PAUSED / COMPLETED / CANCELLED';
COMMENT ON COLUMN campaigns.concurrency     IS '最大并发外呼数';
COMMENT ON COLUMN campaigns.retry_count     IS '失败后最大重呼次数';
COMMENT ON COLUMN campaigns.time_range_start IS '允许外呼的起始时间（每日）';
COMMENT ON COLUMN campaigns.time_range_end   IS '允许外呼的结束时间（每日）';
COMMENT ON COLUMN campaigns.total_cases     IS '案件总数';
COMMENT ON COLUMN campaigns.completed_cases IS '已完成案件数';
COMMENT ON COLUMN campaigns.success_cases   IS '成功案件数';
COMMENT ON COLUMN campaigns.created_by      IS '创建人';
COMMENT ON COLUMN campaigns.created_at      IS '创建时间';
COMMENT ON COLUMN campaigns.updated_at      IS '最后更新时间';

-- campaign_cases 字段注释
COMMENT ON COLUMN campaign_cases.id              IS '关联记录主键';
COMMENT ON COLUMN campaign_cases.tenant_id       IS '租户 ID';
COMMENT ON COLUMN campaign_cases.campaign_id     IS '所属任务 ID';
COMMENT ON COLUMN campaign_cases.case_id         IS '案件 ID（来自 ht-contact）';
COMMENT ON COLUMN campaign_cases.status          IS '案件状态：PENDING / CALLING / SUCCESS / FAILED / RETRY';
COMMENT ON COLUMN campaign_cases.call_count      IS '已呼叫次数';
COMMENT ON COLUMN campaign_cases.last_call_time  IS '最后一次呼叫时间';
COMMENT ON COLUMN campaign_cases.result          IS '呼叫结果描述';
COMMENT ON COLUMN campaign_cases.next_retry_time IS '下次重呼时间';
COMMENT ON COLUMN campaign_cases.created_at      IS '创建时间';
