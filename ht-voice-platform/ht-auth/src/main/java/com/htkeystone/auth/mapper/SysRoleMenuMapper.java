package com.htkeystone.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色-菜单关联 Mapper。
 *
 * @author Xiaohu
 */
@Mapper
public interface SysRoleMenuMapper {

    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    int deleteByRoleId(@Param("roleId") Long roleId);

    int batchInsert(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
}
