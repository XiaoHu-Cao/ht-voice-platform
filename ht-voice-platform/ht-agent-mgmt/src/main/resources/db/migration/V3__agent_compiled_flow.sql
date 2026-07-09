-- 业务智能体流程编译产物（P0 Flow Compiler 输出，供 biz-agent-runtime 加载）
ALTER TABLE agent_config ADD COLUMN IF NOT EXISTS compiled_flow JSONB;

COMMENT ON COLUMN agent_config.compiled_flow IS '流程编译产物 JSON，仅 BUSINESS 类型使用；publish 时写入';
