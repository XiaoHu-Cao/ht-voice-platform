package com.htkeystone.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户-部门关联 Mapper。
 *
 * @author Xiaohu
 */
@Mapper
public interface SysUserDeptMapper {

    List<Long> selectDeptIdsByUserId(@Param("userId") Long userId);

    int deleteByUserId(@Param("userId") Long userId);

    int batchInsert(@Param("userId") Long userId, @Param("deptIds") List<Long> deptIds);

    int countByDeptId(@Param("deptId") Long deptId);
}
