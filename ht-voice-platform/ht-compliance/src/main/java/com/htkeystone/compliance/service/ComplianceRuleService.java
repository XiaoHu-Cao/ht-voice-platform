package com.htkeystone.compliance.service;

import com.htkeystone.compliance.entity.ComplianceRule;
import com.htkeystone.compliance.mapper.ComplianceRuleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 合规规则业务服务。
 * <p>
 * 封装 {@link ComplianceRuleMapper} 操作，提供规则的 CRUD 及查询能力。
 * 供 {@link com.htkeystone.compliance.controller.ComplianceController} 调用。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceRuleService {

    private final ComplianceRuleMapper complianceRuleMapper;

    /**
     * 保存合规规则。
     *
     * @param rule 规则实体
     * @return 保存后的规则实体（含生成的 ID）
     */
    @Transactional
    public ComplianceRule save(ComplianceRule rule) {
        if (rule.getId() == null) {
            // 新增
            complianceRuleMapper.insert(rule);
            log.info("新增合规规则: id={}, tenantId={}, ruleType={}", 
                     rule.getId(), rule.getTenantId(), rule.getRuleType());
        } else {
            // 更新
            complianceRuleMapper.update(rule);
            log.info("更新合规规则: id={}, tenantId={}, ruleType={}", 
                     rule.getId(), rule.getTenantId(), rule.getRuleType());
        }
        return rule;
    }

    /**
     * 按 ID 删除合规规则。
     *
     * @param id 规则 ID
     */
    @Transactional
    public void deleteById(Long id) {
        complianceRuleMapper.deleteById(id);
        log.info("删除合规规则: id={}", id);
    }

    /**
     * 按 ID 查询合规规则。
     *
     * @param id 规则 ID
     * @return 规则实体；不存在返回 null
     */
    @Transactional(readOnly = true)
    public ComplianceRule findById(Long id) {
        ComplianceRule rule = complianceRuleMapper.selectById(id);
        log.debug("查询合规规则: id={}, result={}", id, rule != null);
        return rule;
    }

    /**
     * 按租户 + 规则类型查询已启用的规则列表。
     *
     * @param tenantId 租户 ID
     * @param ruleType 规则类型（可选）
     * @return 规则列表
     */
    @Transactional(readOnly = true)
    public List<ComplianceRule> findByTenantAndType(String tenantId, String ruleType) {
        List<ComplianceRule> rules = complianceRuleMapper.selectByTenantAndType(tenantId, ruleType);
        log.debug("按租户+类型查询合规规则: tenantId={}, ruleType={}, count={}", 
                  tenantId, ruleType, rules.size());
        return rules;
    }

    /**
     * 查询规则列表（分页用）。
     *
     * @param tenantId 租户 ID（可选）
     * @param offset   偏移量
     * @param limit    每页条数
     * @return 规则列表
     */
    @Transactional(readOnly = true)
    public List<ComplianceRule> findAll(String tenantId, int offset, int limit) {
        List<ComplianceRule> rules = complianceRuleMapper.selectAll(tenantId, offset, limit);
        log.debug("查询合规规则列表: tenantId={}, offset={}, limit={}, count={}", 
                  tenantId, offset, limit, rules.size());
        return rules;
    }

    /**
     * 统计规则总数。
     *
     * @param tenantId 租户 ID（可选）
     * @return 总数
     */
    @Transactional(readOnly = true)
    public long countAll(String tenantId) {
        long count = complianceRuleMapper.countAll(tenantId);
        log.debug("统计合规规则总数: tenantId={}, count={}", tenantId, count);
        return count;
    }
}
