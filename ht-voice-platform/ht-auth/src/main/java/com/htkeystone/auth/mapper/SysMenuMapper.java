package com.htkeystone.auth.mapper;

import com.htkeystone.auth.domain.SysMenuEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface SysMenuMapper {

    List<SysMenuEntity> selectVisibleMenusByUserId(@Param("tenantId") String tenantId, @Param("userId") Long userId);

    List<String> selectPermissionsByUserId(@Param("tenantId") String tenantId, @Param("userId") Long userId);

    List<SysMenuEntity> selectAll(@Param("tenantId") String tenantId);

    SysMenuEntity selectById(@Param("id") Long id, @Param("tenantId") String tenantId);

    int countChildren(@Param("parentId") Long parentId, @Param("tenantId") String tenantId);

    int insert(SysMenuEntity entity);

    int update(SysMenuEntity entity);

    int deleteById(@Param("id") Long id, @Param("tenantId") String tenantId);
}
