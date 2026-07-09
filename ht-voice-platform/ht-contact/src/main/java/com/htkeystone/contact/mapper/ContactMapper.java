package com.htkeystone.contact.mapper;

import com.htkeystone.contact.entity.Contact;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 客户 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface ContactMapper {

    /**
     * 按租户和手机号查询客户。
     *
     * @param tenantId 租户 ID
     * @param phone    手机号码
     * @return 客户实体；若无记录返回 null
     */
    Contact selectByPhone(@Param("tenantId") String tenantId, @Param("phone") String phone);

    /**
     * 查询公海客户列表（未分配催收员的客户）。
     *
     * @param tenantId 租户 ID
     * @param name     姓名模糊搜索（可选）
     * @param phone    手机号（可选）
     * @param limit    每页条数
     * @param offset   偏移量
     * @return 客户列表
     */
    List<Contact> selectPublicSeaList(@Param("tenantId") String tenantId,
                                      @Param("name") String name,
                                      @Param("phone") String phone,
                                      @Param("limit") int limit,
                                      @Param("offset") int offset);

    /**
     * 统计公海客户总数。
     *
     * @param tenantId 租户 ID
     * @param name     姓名模糊搜索（可选）
     * @param phone    手机号（可选）
     * @return 总数
     */
    long countPublicSea(@Param("tenantId") String tenantId,
                        @Param("name") String name,
                        @Param("phone") String phone);

    /**
     * 插入客户记录。
     *
     * @param contact 客户实体
     * @return 影响行数
     */
    int insert(Contact contact);

    /**
     * 批量插入客户记录。
     *
     * @param contacts 客户列表
     * @return 影响行数
     */
    int batchInsert(@Param("contacts") List<Contact> contacts);
}
