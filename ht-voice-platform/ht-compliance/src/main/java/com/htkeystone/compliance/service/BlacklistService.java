package com.htkeystone.compliance.service;

import com.htkeystone.compliance.entity.Blacklist;
import com.htkeystone.compliance.mapper.BlacklistMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 黑名单业务服务。
 * <p>
 * 封装 {@link BlacklistMapper} 操作，提供黑名单的增删查能力。
 * 供 {@link com.htkeystone.compliance.controller.ComplianceController} 调用。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BlacklistService {

    private final BlacklistMapper blacklistMapper;

    /**
     * 添加黑名单记录。
     *
     * @param blacklist 黑名单实体
     * @return 保存后的黑名单实体（含生成的 ID）
     */
    @Transactional
    public Blacklist addBlacklist(Blacklist blacklist) {
        blacklistMapper.insert(blacklist);
        log.info("添加黑名单记录: id={}, tenantId={}, phone={}, reason={}", 
                 blacklist.getId(), blacklist.getTenantId(), blacklist.getPhone(), blacklist.getReason());
        return blacklist;
    }

    /**
     * 按 ID 查询黑名单记录。
     *
     * @param id 黑名单记录 ID
     * @return 黑名单实体；不存在返回 null
     */
    @Transactional(readOnly = true)
    public Blacklist findById(Long id) {
        Blacklist blacklist = blacklistMapper.selectById(id);
        log.debug("查询黑名单记录: id={}, result={}", id, blacklist != null);
        return blacklist;
    }

    /**
     * 按 ID 移除黑名单记录。
     *
     * @param id 黑名单记录 ID
     */
    @Transactional
    public void removeById(Long id) {
        blacklistMapper.deleteById(id);
        log.info("移除黑名单记录: id={}", id);
    }

    /**
     * 按租户 + 号码查询是否在黑名单中（用于拨号前校验）。
     *
     * @param tenantId 租户 ID
     * @param phone    被叫号码
     * @return 黑名单实体；不在黑名单中返回 null
     */
    @Transactional(readOnly = true)
    public Blacklist checkBlacklist(String tenantId, String phone) {
        Blacklist blacklist = blacklistMapper.selectByTenantAndPhone(tenantId, phone);
        log.debug("检查黑名单: tenantId={}, phone={}, isBlocked={}", 
                  tenantId, phone, blacklist != null);
        return blacklist;
    }

    /**
     * 查询黑名单列表（分页用）。
     *
     * @param tenantId 租户 ID
     * @param offset   偏移量
     * @param limit    每页条数
     * @return 黑名单列表
     */
    @Transactional(readOnly = true)
    public List<Blacklist> findAll(String tenantId, int offset, int limit) {
        List<Blacklist> blacklists = blacklistMapper.selectAll(tenantId, offset, limit);
        log.debug("查询黑名单列表: tenantId={}, offset={}, limit={}, count={}", 
                  tenantId, offset, limit, blacklists.size());
        return blacklists;
    }

    /**
     * 统计黑名单总数。
     *
     * @param tenantId 租户 ID
     * @return 总数
     */
    @Transactional(readOnly = true)
    public long countAll(String tenantId) {
        long count = blacklistMapper.countAll(tenantId);
        log.debug("统计黑名单总数: tenantId={}, count={}", tenantId, count);
        return count;
    }
}
