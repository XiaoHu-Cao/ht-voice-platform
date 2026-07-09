package com.htkeystone.compliance.service;

import com.htkeystone.compliance.entity.CallFrequencyLimit;
import com.htkeystone.compliance.mapper.CallFrequencyLimitMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 呼叫频次限制业务服务。
 * <p>
 * 封装 {@link CallFrequencyLimitMapper} 操作，提供频次规则的 CRUD 及校验能力。
 * 供 {@link com.htkeystone.compliance.controller.ComplianceController} 调用。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrequencyLimitService {

    private final CallFrequencyLimitMapper frequencyLimitMapper;

    /**
     * 保存频次限制规则。
     *
     * @param limit 频次规则实体
     * @return 保存后的规则实体（含生成的 ID）
     */
    @Transactional
    public CallFrequencyLimit save(CallFrequencyLimit limit) {
        if (limit.getId() == null) {
            // 新增
            frequencyLimitMapper.insert(limit);
            log.info("新增频次限制规则: id={}, tenantId={}", 
                     limit.getId(), limit.getTenantId());
        } else {
            // 更新
            frequencyLimitMapper.update(limit);
            log.info("更新频次限制规则: id={}, tenantId={}", 
                     limit.getId(), limit.getTenantId());
        }
        return limit;
    }

    /**
     * 按 ID 删除频次限制规则。
     *
     * @param id 规则 ID
     */
    @Transactional
    public void deleteById(Long id) {
        frequencyLimitMapper.deleteById(id);
        log.info("删除频次限制规则: id={}", id);
    }

    /**
     * 按租户查询频次限制规则。
     *
     * @param tenantId 租户 ID
     * @return 频次规则实体；不存在返回 null
     */
    @Transactional(readOnly = true)
    public CallFrequencyLimit findByTenantId(String tenantId) {
        CallFrequencyLimit limit = frequencyLimitMapper.selectByTenantId(tenantId);
        log.debug("查询频次限制规则: tenantId={}, exists={}", tenantId, limit != null);
        return limit;
    }

    /**
     * 检查指定号码在指定时间段内是否超出频次限制。
     * <p>
     * 注意：当前阶段通话记录表尚未实现，此方法暂返回 false（不过频）。
     * P1 阶段需对接 ht-campaign 或 ht-call-control 的通话记录表进行实际校验。
     *
     * @param tenantId  租户 ID
     * @param phone     被叫号码
     * @param limit     频次规则（包含每日/每周限制）
     * @return 是否超频：true=超出限制，false=未超频
     */
    @Transactional(readOnly = true)
    public boolean isOverFrequency(String tenantId, String phone, CallFrequencyLimit limit) {
        // 注意：当前阶段通话记录表尚未实现，此方法暂返回 false（不过频）
        // P1 阶段需对接 ht-campaign 或 ht-call-control 的通话记录表进行实际校验
        
        if (limit == null) {
            log.warn("未找到频次限制规则，视为不限频: tenantId={}", tenantId);
            return false;
        }
        
        log.debug("检查频次限制: tenantId={}, phone={}, limit={}", tenantId, phone, limit);
        
        // 暂时返回 false，因为无法统计实际通话次数
        return false;
    }
}
