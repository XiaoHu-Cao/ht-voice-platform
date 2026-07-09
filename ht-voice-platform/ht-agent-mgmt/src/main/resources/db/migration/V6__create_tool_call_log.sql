-- Tool 调用日志表 - 记录所有 Agent Tool 的执行情况
-- @author Xiaohu
CREATE TABLE IF NOT EXISTS tool_call_logs (
    id BIGSERIAL PRIMARY KEY,
    trace_id VARCHAR(64) NOT NULL,
    span_id VARCHAR(64),
    parent_span_id VARCHAR(64),
    agent_id VARCHAR(64) NOT NULL,
    agent_name VARCHAR(128),
    session_id VARCHAR(64),
    call_id VARCHAR(64),
    tool_name VARCHAR(128) NOT NULL,
    tool_category VARCHAR(32),
    request_params JSONB,
    response_data JSONB,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    execution_time_ms INTEGER NOT NULL,
    tenant_id VARCHAR(64) NOT NULL,
    caller_type VARCHAR(32),
    ip_address VARCHAR(45),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_status CHECK (status IN ('SUCCESS', 'ERROR', 'TIMEOUT'))
);

-- 索引
CREATE INDEX idx_tool_call_logs_trace_id ON tool_call_logs(trace_id);
CREATE INDEX idx_tool_call_logs_agent_created ON tool_call_logs(agent_id, created_at DESC);
CREATE INDEX idx_tool_call_logs_tool_name ON tool_call_logs(tool_name, created_at DESC);
CREATE INDEX idx_tool_call_logs_status ON tool_call_logs(status);
CREATE INDEX idx_tool_call_logs_tenant_created ON tool_call_logs(tenant_id, created_at DESC);

-- 注释
COMMENT ON TABLE tool_call_logs IS 'Tool 调用日志表 - 记录所有 Agent Tool 的执行情况';
COMMENT ON COLUMN tool_call_logs.id IS '自增主键';
COMMENT ON COLUMN tool_call_logs.trace_id IS '全链路追踪 ID';
COMMENT ON COLUMN tool_call_logs.span_id IS '当前 Span ID，用于链路追踪';
COMMENT ON COLUMN tool_call_logs.parent_span_id IS '父 Span ID，用于链路追踪';
COMMENT ON COLUMN tool_call_logs.agent_id IS '智能体 ID';
COMMENT ON COLUMN tool_call_logs.agent_name IS '智能体名称';
COMMENT ON COLUMN tool_call_logs.session_id IS '会话 ID';
COMMENT ON COLUMN tool_call_logs.call_id IS '通话 ID';
COMMENT ON COLUMN tool_call_logs.tool_name IS 'Tool 名称，对应 registry.py 中注册的函数名';
COMMENT ON COLUMN tool_call_logs.tool_category IS 'Tool 分类，如 LLM、HTTP、DB、EXTERNAL 等';
COMMENT ON COLUMN tool_call_logs.request_params IS '请求参数，JSON 格式';
COMMENT ON COLUMN tool_call_logs.response_data IS '响应数据，JSON 格式';
COMMENT ON COLUMN tool_call_logs.status IS '执行状态：SUCCESS / ERROR / TIMEOUT';
COMMENT ON COLUMN tool_call_logs.error_message IS '错误信息，仅 status=ERROR 时有值';
COMMENT ON COLUMN tool_call_logs.execution_time_ms IS '执行耗时（毫秒）';
COMMENT ON COLUMN tool_call_logs.tenant_id IS '租户 ID';
COMMENT ON COLUMN tool_call_logs.caller_type IS '调用方类型，如 AGENT、SYSTEM、USER';
COMMENT ON COLUMN tool_call_logs.ip_address IS '调用方 IP 地址';
COMMENT ON COLUMN tool_call_logs.created_at IS '记录创建时间';
