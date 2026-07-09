package com.htkeystone.auth.mapper;

import com.htkeystone.auth.domain.SysUserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface SysUserMapper {

    SysUserEntity selectByTenantAndUsername(
            @Param("tenantId") String tenantId,
            @Param("username") String username,
            @Param("status") Short status);

    SysUserEntity selectByIdAndTenant(
            @Param("id") Long id,
            @Param("tenantId") String tenantId,
            @Param("status") Short status);

    SysUserEntity selectById(@Param("id") Long id, @Param("tenantId") String tenantId);

    SysUserEntity selectByUsername(@Param("tenantId") String tenantId, @Param("username") String username);

    long countByQuery(
            @Param("tenantId") String tenantId,
            @Param("username") String username,
            @Param("nickname") String nickname,
            @Param("status") Short status);

    List<SysUserEntity> selectPage(
            @Param("tenantId") String tenantId,
            @Param("username") String username,
            @Param("nickname") String nickname,
            @Param("status") Short status,
            @Param("offset") int offset,
            @Param("limit") int limit);

    int insert(SysUserEntity entity);

    int update(SysUserEntity entity);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int deleteById(@Param("id") Long id, @Param("tenantId") String tenantId);

    int updateLoginInfo(
            @Param("id") Long id,
            @Param("loginIp") String loginIp,
            @Param("loginTime") LocalDateTime loginTime);
}
