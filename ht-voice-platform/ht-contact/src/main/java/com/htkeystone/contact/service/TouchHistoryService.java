package com.htkeystone.contact.service;

import com.htkeystone.contact.entity.TouchHistory;
import com.htkeystone.contact.mapper.TouchHistoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 触达历史业务服务。
 * <p>
 * 封装 {@link TouchHistoryMapper} 操作，提供触达记录查询能力。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TouchHistoryService {

    /** 默认查询条数上限 */
    private static final int DEFAULT_LIMIT = 50;

    private final TouchHistoryMapper touchHistoryMapper;

    /**
     * 按案件 ID 查询触达历史。
     * <p>
     * 结果按触达时间降序排列。
     *
     * @param caseId 案件 ID
     * @param limit  返回条数上限；若为 null 则使用默认值 {@value #DEFAULT_LIMIT}
     * @return 触达历史列表
     */
    @Transactional(readOnly = true)
    public List<TouchHistory> listByCaseId(Long caseId, Integer limit) {
        int effectiveLimit = (limit != null && limit > 0) ? limit : DEFAULT_LIMIT;
        List<TouchHistory> records = touchHistoryMapper.selectByCaseId(caseId, effectiveLimit);
        log.debug("触达历史查询: caseId={}, limit={}, 共 {} 条", caseId, effectiveLimit, records.size());
        return records;
    }
}
