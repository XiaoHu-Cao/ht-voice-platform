-- 初始化演示智能体（便于前端联调）
INSERT INTO agent_config (
    id, tenant_id, name, type, version, status,
    model_config, system_prompt, tool_ids, voice_config, description
) VALUES (
    'agent-demo-001',
    'default',
    '催收外呼智能体',
    'VOICE',
    1,
    'ACTIVE',
    '{"mode":"cascade","llm":"qwen-plus","asr":"xunfei","tts":"cosyvoice"}'::jsonb,
    '你是专业、合规的催收外呼专员。禁止威胁、辱骂客户；不得承诺未经授权的减免方案。',
    '["query_debt_info","transfer_to_human","check_compliance_pre_dial"]'::jsonb,
    '{"voiceId":"default","speed":1.0}'::jsonb,
    'P0 演示数据，用于外呼闭环联调'
);
