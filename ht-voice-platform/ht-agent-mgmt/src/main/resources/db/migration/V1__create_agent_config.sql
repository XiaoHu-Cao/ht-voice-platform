-- 智能体配置表（版本化存储，供 Voice/Business/Post Agent 运行时加载）
CREATE TABLE agent_config (
    id                 VARCHAR(32)  PRIMARY KEY,
    tenant_id          VARCHAR(32)  NOT NULL,
    name               VARCHAR(128) NOT NULL,
    type               VARCHAR(32)  NOT NULL,
    version            INT          NOT NULL DEFAULT 1,
    status             VARCHAR(16)  NOT NULL DEFAULT 'DRAFT',
    model_config       JSONB,
    system_prompt      TEXT,
    flow_def           JSONB,
    tool_ids           JSONB,
    knowledge_base_ids JSONB,
    voice_config       JSONB,
    compliance_rules   JSONB,
    description        VARCHAR(512),
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_agent_config_tenant ON agent_config (tenant_id);
CREATE INDEX idx_agent_config_tenant_status ON agent_config (tenant_id, status);
CREATE INDEX idx_agent_config_tenant_type ON agent_config (tenant_id, type);

COMMENT ON TABLE agent_config IS '大模型语音/业务智能体配置';
COMMENT ON COLUMN agent_config.type IS 'VOICE | BUSINESS | POST_PROCESS';
COMMENT ON COLUMN agent_config.status IS 'DRAFT | ACTIVE | DEPRECATED';
