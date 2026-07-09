-- 客户与案件相关表结构
-- @author Xiaohu

-- ============================================================
-- 1. contacts 客户基本信息表
-- ============================================================
CREATE TABLE IF NOT EXISTS contacts (
    id          BIGSERIAL       PRIMARY KEY,
    tenant_id   VARCHAR(64)     NOT NULL,
    name        VARCHAR(128)    NOT NULL,
    phone       VARCHAR(32)     NOT NULL,
    id_card     VARCHAR(32),
    address     VARCHAR(512),
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_contacts_tenant_phone ON contacts(tenant_id, phone);
CREATE INDEX idx_contacts_tenant_created ON contacts(tenant_id, created_at DESC);

COMMENT ON TABLE contacts IS '客户基本信息表';
COMMENT ON COLUMN contacts.id IS '自增主键';
COMMENT ON COLUMN contacts.tenant_id IS '租户 ID';
COMMENT ON COLUMN contacts.name IS '客户姓名';
COMMENT ON COLUMN contacts.phone IS '手机号码';
COMMENT ON COLUMN contacts.id_card IS '身份证号（脱敏存储）';
COMMENT ON COLUMN contacts.address IS '联系地址';
COMMENT ON COLUMN contacts.created_at IS '记录创建时间';
COMMENT ON COLUMN contacts.updated_at IS '记录更新时间';

-- ============================================================
-- 2. cases 案件信息表
-- ============================================================
CREATE TABLE IF NOT EXISTS cases (
    id                  BIGSERIAL       PRIMARY KEY,
    tenant_id           VARCHAR(64)     NOT NULL,
    contact_id          BIGINT          NOT NULL REFERENCES contacts(id),
    debtor_name         VARCHAR(128)    NOT NULL,
    total_amount        NUMERIC(14,2)   NOT NULL DEFAULT 0,
    principal_amount    NUMERIC(14,2)   NOT NULL DEFAULT 0,
    interest_amount     NUMERIC(14,2)   NOT NULL DEFAULT 0,
    penalty_amount      NUMERIC(14,2)   NOT NULL DEFAULT 0,
    overdue_days        INTEGER         NOT NULL DEFAULT 0,
    product_type        VARCHAR(64),
    contract_no         VARCHAR(128),
    status              VARCHAR(32)     NOT NULL DEFAULT 'PENDING',
    assigned_collector_id VARCHAR(64),
    deleted             BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_case_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'))
);

CREATE INDEX idx_cases_tenant_status ON cases(tenant_id, status);
CREATE INDEX idx_cases_contact_id ON cases(contact_id);
CREATE INDEX idx_cases_tenant_created ON cases(tenant_id, created_at DESC);
CREATE INDEX idx_cases_contract_no ON cases(contract_no);

COMMENT ON TABLE cases IS '案件信息表';
COMMENT ON COLUMN cases.id IS '自增主键';
COMMENT ON COLUMN cases.tenant_id IS '租户 ID';
COMMENT ON COLUMN cases.contact_id IS '关联客户 ID';
COMMENT ON COLUMN cases.debtor_name IS '债务人姓名';
COMMENT ON COLUMN cases.total_amount IS '欠款总金额';
COMMENT ON COLUMN cases.principal_amount IS '本金金额';
COMMENT ON COLUMN cases.interest_amount IS '利息金额';
COMMENT ON COLUMN cases.penalty_amount IS '罚息/违约金金额';
COMMENT ON COLUMN cases.overdue_days IS '逾期天数';
COMMENT ON COLUMN cases.product_type IS '产品类型（如信用卡、消费贷等）';
COMMENT ON COLUMN cases.contract_no IS '合同编号';
COMMENT ON COLUMN cases.status IS '案件状态：PENDING / IN_PROGRESS / RESOLVED / CLOSED';
COMMENT ON COLUMN cases.assigned_collector_id IS ' assigned 催收员 ID';
COMMENT ON COLUMN cases.deleted IS '软删除标记';
COMMENT ON COLUMN cases.created_at IS '记录创建时间';
COMMENT ON COLUMN cases.updated_at IS '记录更新时间';

-- ============================================================
-- 3. touch_history 触达历史表
-- ============================================================
CREATE TABLE IF NOT EXISTS touch_history (
    id          BIGSERIAL       PRIMARY KEY,
    tenant_id   VARCHAR(64)     NOT NULL,
    case_id     BIGINT          NOT NULL REFERENCES cases(id),
    channel     VARCHAR(32)     NOT NULL,
    result      VARCHAR(32)     NOT NULL,
    attempt_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    operator_id VARCHAR(64),
    summary     TEXT,
    CONSTRAINT chk_touch_channel CHECK (channel IN ('PHONE', 'SMS', 'AI_CALL', 'LETTER', 'VISIT')),
    CONSTRAINT chk_touch_result CHECK (result IN ('SUCCESS', 'NO_ANSWER', 'BUSY', 'REJECTED', 'INVALID'))
);

CREATE INDEX idx_touch_history_case_id ON touch_history(case_id, attempt_time DESC);
CREATE INDEX idx_touch_history_tenant_time ON touch_history(tenant_id, attempt_time DESC);

COMMENT ON TABLE touch_history IS '触达历史表';
COMMENT ON COLUMN touch_history.id IS '自增主键';
COMMENT ON COLUMN touch_history.tenant_id IS '租户 ID';
COMMENT ON COLUMN touch_history.case_id IS '关联案件 ID';
COMMENT ON COLUMN touch_history.channel IS '触达渠道：PHONE / SMS / AI_CALL / LETTER / VISIT';
COMMENT ON COLUMN touch_history.result IS '触达结果：SUCCESS / NO_ANSWER / BUSY / REJECTED / INVALID';
COMMENT ON COLUMN touch_history.attempt_time IS '触达时间';
COMMENT ON COLUMN touch_history.operator_id IS '操作人 ID（坐席/系统）';
COMMENT ON COLUMN touch_history.summary IS '触达摘要/备注';
