package com.htkeystone.contact.service;

import com.htkeystone.common.exception.BusinessException;
import com.htkeystone.common.web.PageResult;
import com.htkeystone.contact.dto.CaseCreateRequest;
import com.htkeystone.contact.dto.CaseQuery;
import com.htkeystone.contact.dto.CaseUpdateRequest;
import com.htkeystone.contact.entity.CaseEntity;
import com.htkeystone.contact.mapper.CaseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 案件业务服务。
 * <p>
 * 封装 {@link CaseMapper} 操作，提供案件 CRUD 及欠款查询能力。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaseService {

    private final CaseMapper caseMapper;

    /**
     * 分页查询案件列表。
     *
     * @param tenantId 租户 ID
     * @param query    查询条件
     * @return 分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<CaseEntity> listCases(String tenantId, CaseQuery query) {
        int page = query.getPage() != null ? query.getPage() : 0;
        int size = query.getSize() != null ? query.getSize() : 20;
        int offset = page * size;

        // 多条件搜索
        long total = caseMapper.countSearchCases(tenantId, query.getStatus(),
                query.getDebtorName(), query.getContractNo(), query.getProductType());
        List<CaseEntity> items = caseMapper.searchCases(tenantId, query.getStatus(),
                query.getDebtorName(), query.getContractNo(), query.getProductType(),
                size, offset);

        log.debug("案件列表查询: tenantId={}, total={}, page={}", tenantId, total, page);
        return PageResult.<CaseEntity>builder()
                .items(items)
                .total(total)
                .page(page)
                .size(size)
                .build();
    }

    /**
     * 查询案件详情。
     *
     * @param tenantId 租户 ID
     * @param caseId   案件 ID
     * @return 案件实体
     * @throws BusinessException 案件不存在时抛出
     */
    @Transactional(readOnly = true)
    public CaseEntity getCase(String tenantId, Long caseId) {
        CaseEntity caseEntity = caseMapper.selectByIdAndTenant(caseId, tenantId);
        if (caseEntity == null) {
            throw new BusinessException(404, "案件不存在");
        }
        return caseEntity;
    }

    /**
     * 创建案件。
     * <p>
     * 自动计算 totalAmount = principalAmount + interestAmount + penaltyAmount。
     *
     * @param tenantId 租户 ID
     * @param request  创建请求
     * @return 新建案件实体
     */
    @Transactional
    public CaseEntity createCase(String tenantId, CaseCreateRequest request) {
        // 计算总金额
        BigDecimal principal = request.getPrincipalAmount() != null ? request.getPrincipalAmount() : BigDecimal.ZERO;
        BigDecimal interest = request.getInterestAmount() != null ? request.getInterestAmount() : BigDecimal.ZERO;
        BigDecimal penalty = request.getPenaltyAmount() != null ? request.getPenaltyAmount() : BigDecimal.ZERO;
        BigDecimal totalAmount = principal.add(interest).add(penalty);

        CaseEntity caseEntity = CaseEntity.builder()
                .tenantId(tenantId)
                .contactId(request.getContactId())
                .debtorName(request.getDebtorName())
                .totalAmount(totalAmount)
                .principalAmount(principal)
                .interestAmount(interest)
                .penaltyAmount(penalty)
                .overdueDays(request.getOverdueDays() != null ? request.getOverdueDays() : 0)
                .productType(request.getProductType())
                .contractNo(request.getContractNo())
                .status("PENDING")
                .assignedCollectorId(request.getAssignedCollectorId())
                .build();

        caseMapper.insert(caseEntity);
        log.info("案件创建成功: caseId={}, tenantId={}", caseEntity.getId(), tenantId);
        return caseEntity;
    }

    /**
     * 更新案件。
     *
     * @param tenantId 租户 ID
     * @param caseId   案件 ID
     * @param request  更新请求
     * @return 更新后的案件实体
     */
    @Transactional
    public CaseEntity updateCase(String tenantId, Long caseId, CaseUpdateRequest request) {
        // 先查询原案件
        CaseEntity existing = getCase(tenantId, caseId);

        // 合并更新字段
        BigDecimal principal = request.getPrincipalAmount() != null ? request.getPrincipalAmount() : existing.getPrincipalAmount();
        BigDecimal interest = request.getInterestAmount() != null ? request.getInterestAmount() : existing.getInterestAmount();
        BigDecimal penalty = request.getPenaltyAmount() != null ? request.getPenaltyAmount() : existing.getPenaltyAmount();
        BigDecimal totalAmount = principal.add(interest).add(penalty);

        existing.setStatus(request.getStatus() != null ? request.getStatus() : existing.getStatus());
        existing.setPrincipalAmount(principal);
        existing.setInterestAmount(interest);
        existing.setPenaltyAmount(penalty);
        existing.setTotalAmount(totalAmount);
        existing.setOverdueDays(request.getOverdueDays() != null ? request.getOverdueDays() : existing.getOverdueDays());
        existing.setAssignedCollectorId(request.getAssignedCollectorId() != null
                ? request.getAssignedCollectorId() : existing.getAssignedCollectorId());

        caseMapper.update(existing);
        log.info("案件更新成功: caseId={}, tenantId={}", caseId, tenantId);
        return caseMapper.selectByIdAndTenant(caseId, tenantId);
    }

    /**
     * 软删除案件。
     *
     * @param tenantId 租户 ID
     * @param caseId   案件 ID
     */
    @Transactional
    public void deleteCase(String tenantId, Long caseId) {
        // 确认案件存在
        getCase(tenantId, caseId);
        int affected = caseMapper.softDelete(caseId, tenantId);
        if (affected == 0) {
            throw new BusinessException("删除案件失败");
        }
        log.info("案件软删除成功: caseId={}, tenantId={}", caseId, tenantId);
    }

    /**
     * 查询案件欠款信息。
     *
     * @param caseId 案件 ID
     * @return 欠款详情 Map
     * @throws BusinessException 案件不存在时抛出
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getDebtInfo(Long caseId) {
        Map<String, Object> debtInfo = caseMapper.selectWithDebtInfo(caseId);
        if (debtInfo == null || debtInfo.isEmpty()) {
            throw new BusinessException(404, "案件不存在");
        }
        return debtInfo;
    }
}
