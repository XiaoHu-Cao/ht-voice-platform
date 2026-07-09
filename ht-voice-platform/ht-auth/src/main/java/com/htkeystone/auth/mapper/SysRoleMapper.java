package com.htkeystone.auth.mapper;

import com.htkeystone.auth.domain.SysRoleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface SysRoleMapper {

    List<SysRoleEntity> selectByUserId(@Param("tenantId") String tenantId, @Param("userId") Long userId);

    List<SysRoleEntity> selectAll(@Param("tenantId") String tenantId);

    SysRoleEntity selectById(@Param("id") Long id, @Param("tenantId") String tenantId);

    SysRoleEntity selectByRoleKey(@Param("tenantId") String tenantId, @Param("roleKey") String roleKey);

    int insert(SysRoleEntity entity);

    int update(SysRoleEntity entity);

    int deleteById(@Param("id") Long id, @Param("tenantId") String tenantId);
}
