package com.htkeystone.compliance.mapper;

import com.htkeystone.compliance.entity.CallFrequencyLimit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;

/**
 * 呼叫频次限制 Mapper（SQL 见 XML）。
 * <p>
 * 提供频次规则的 CRUD 及拨号前校验所需的统计查询。
 *
 * @author Xiaohu
 */
@Mapper
public interface CallFrequencyLimitMapper {

    /**
     * 插入一条频次规则。
     *
     * @param limit 频次规则实体
     * @return 影响行数
     */
    int insert(CallFrequencyLimit limit);

    /**
     * 更新频次规则。
     *
     * @param limit 频次规则实体（含 id）
     * @return 影响行数
     */
    int update(CallFrequencyLimit limit);

    /**
     * 按 ID 删除频次规则。
     *
     * @param id 规则 ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 按租户查询频次规则。
     *
     * @param tenantId 租户 ID
     * @return 频次规则实体；不存在返回 null
     */
    CallFrequencyLimit selectByTenantId(@Param("tenantId") String tenantId);

    /**
     * 统计指定号码在时间范围内的呼叫次数。
     * <p>
     * 注意：当前阶段通话记录表尚未实现，此方法暂返回 0。
     * P1 阶段需对接 ht-campaign 或 ht-call-control 的通话记录表。
     *
     * @param tenantId  租户 ID
     * @param phone     被叫号码
     * @param startTime 起始时间（含）
     * @param endTime   结束时间（含）
     * @return 呼叫次数
     */
    long countCallsInRange(@Param("tenantId") String tenantId,
                           @Param("phone") String phone,
                           @Param("startTime") OffsetDateTime startTime,
                           @Param("endTime") OffsetDateTime endTime);
}
