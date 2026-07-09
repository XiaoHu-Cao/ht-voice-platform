package com.htkeystone.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户-角色关联 Mapper。
 *
 * @author Xiaohu
 */
@Mapper
public interface SysUserRoleMapper {

    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    int deleteByUserId(@Param("userId") Long userId);

    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    int countByRoleId(@Param("roleId") Long roleId);
}
