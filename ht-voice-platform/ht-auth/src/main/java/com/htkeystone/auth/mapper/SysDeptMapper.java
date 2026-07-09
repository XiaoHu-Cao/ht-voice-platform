package com.htkeystone.auth.mapper;

import com.htkeystone.auth.domain.SysDeptEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface SysDeptMapper {

    List<SysDeptEntity> selectByUserId(@Param("tenantId") String tenantId, @Param("userId") Long userId);

    List<SysDeptEntity> selectAll(@Param("tenantId") String tenantId);

    SysDeptEntity selectById(@Param("id") Long id, @Param("tenantId") String tenantId);

    int countChildren(@Param("parentId") Long parentId, @Param("tenantId") String tenantId);

    int insert(SysDeptEntity entity);

    int update(SysDeptEntity entity);

    int deleteById(@Param("id") Long id, @Param("tenantId") String tenantId);
}
