package com.htkeystone.contact.mapper;

import com.htkeystone.contact.entity.CaseEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 案件 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface CaseMapper {

    /**
     * 按 ID 和租户查询案件。
     *
     * @param id       案件 ID
     * @param tenantId 租户 ID
     * @return 案件实体；若无记录返回 null
     */
    CaseEntity selectByIdAndTenant(@Param("id") Long id, @Param("tenantId") String tenantId);

    /**
     * 按状态查询案件列表。
     *
     * @param tenantId 租户 ID
     * @param status   案件状态（可选）
     * @param limit    每页条数
     * @param offset   偏移量
     * @return 案件列表
     */
    List<CaseEntity> selectByStatus(@Param("tenantId") String tenantId,
                                    @Param("status") String status,
                                    @Param("limit") int limit,
                                    @Param("offset") int offset);

    /**
     * 统计按状态筛选的案件总数。
     *
     * @param tenantId 租户 ID
     * @param status   案件状态（可选）
     * @return 总数
     */
    long countByStatus(@Param("tenantId") String tenantId, @Param("status") String status);

    /**
     * 查询案件详情（含欠款信息）。
     *
     * @param caseId 案件 ID
     * @return 包含案件及欠款详情的 Map
     */
    Map<String, Object> selectWithDebtInfo(@Param("caseId") Long caseId);

    /**
     * 插入案件记录。
     *
     * @param caseEntity 案件实体
     * @return 影响行数
     */
    int insert(CaseEntity caseEntity);

    /**
     * 更新案件记录。
     *
     * @param caseEntity 案件实体
     * @return 影响行数
     */
    int update(CaseEntity caseEntity);

    /**
     * 软删除案件（标记 deleted = true）。
     *
     * @param id       案件 ID
     * @param tenantId 租户 ID
     * @return 影响行数
     */
    int softDelete(@Param("id") Long id, @Param("tenantId") String tenantId);

    /**
     * 按多条件搜索案件列表。
     *
     * @param tenantId    租户 ID
     * @param status      状态（可选）
     * @param debtorName  债务人姓名模糊搜索（可选）
     * @param contractNo  合同编号（可选）
     * @param productType 产品类型（可选）
     * @param limit       每页条数
     * @param offset      偏移量
     * @return 案件列表
     */
    List<CaseEntity> searchCases(@Param("tenantId") String tenantId,
                                 @Param("status") String status,
                                 @Param("debtorName") String debtorName,
                                 @Param("contractNo") String contractNo,
                                 @Param("productType") String productType,
                                 @Param("limit") int limit,
                                 @Param("offset") int offset);

    /**
     * 统计按多条件搜索的案件总数。
     *
     * @param tenantId    租户 ID
     * @param status      状态（可选）
     * @param debtorName  债务人姓名模糊搜索（可选）
     * @param contractNo  合同编号（可选）
     * @param productType 产品类型（可选）
     * @return 总数
     */
    long countSearchCases(@Param("tenantId") String tenantId,
                          @Param("status") String status,
                          @Param("debtorName") String debtorName,
                          @Param("contractNo") String contractNo,
                          @Param("productType") String productType);
}
