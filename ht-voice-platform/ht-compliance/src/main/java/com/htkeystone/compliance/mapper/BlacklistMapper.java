package com.htkeystone.compliance.mapper;

import com.htkeystone.compliance.entity.Blacklist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 黑名单 Mapper（SQL 见 XML）。
 * <p>
 * 提供黑名单的增删查及按号码精确匹配能力。
 *
 * @author Xiaohu
 */
@Mapper
public interface BlacklistMapper {

    /**
     * 插入一条黑名单记录。
     *
     * @param blacklist 黑名单实体
     * @return 影响行数
     */
    int insert(Blacklist blacklist);

    /**
     * 按 ID 查询黑名单记录。
     *
     * @param id 黑名单 ID
     * @return 黑名单实体；不存在返回 null
     */
    Blacklist selectById(@Param("id") Long id);

    /**
     * 按 ID 删除黑名单记录。
     *
     * @param id 黑名单 ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 按租户 + 号码查询黑名单（用于拨号前校验）。
     * <p>
     * 仅返回未过期的记录（expires_at IS NULL OR expires_at > NOW()）。
     *
     * @param tenantId 租户 ID
     * @param phone    被叫号码
     * @return 黑名单实体；不在黑名单中返回 null
     */
    Blacklist selectByTenantAndPhone(@Param("tenantId") String tenantId,
                                     @Param("phone") String phone);

    /**
     * 查询黑名单列表（分页用）。
     *
     * @param tenantId 租户 ID
     * @param offset   偏移量
     * @param limit    每页条数
     * @return 黑名单列表
     */
    List<Blacklist> selectAll(@Param("tenantId") String tenantId,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    /**
     * 统计黑名单总数。
     *
     * @param tenantId 租户 ID
     * @return 总数
     */
    long countAll(@Param("tenantId") String tenantId);
}
