package com.htkeystone.contact.service;

import com.htkeystone.common.exception.BusinessException;
import com.htkeystone.contact.dto.ContactImportRequest;
import com.htkeystone.contact.dto.PublicSeaQuery;
import com.htkeystone.contact.entity.Contact;
import com.htkeystone.contact.mapper.ContactMapper;
import com.htkeystone.common.web.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户业务服务。
 * <p>
 * 封装 {@link ContactMapper} 操作，提供客户导入、公海查询等能力。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactMapper contactMapper;

    /**
     * 按手机号查询客户。
     *
     * @param tenantId 租户 ID
     * @param phone    手机号码
     * @return 客户实体；若无记录返回 null
     */
    @Transactional(readOnly = true)
    public Contact getByPhone(String tenantId, String phone) {
        return contactMapper.selectByPhone(tenantId, phone);
    }

    /**
     * 查询公海客户列表（未分配催收员的客户）。
     *
     * @param tenantId 租户 ID
     * @param query    查询条件
     * @return 分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<Contact> listPublicSea(String tenantId, PublicSeaQuery query) {
        int page = query.getPage() != null ? query.getPage() : 0;
        int size = query.getSize() != null ? query.getSize() : 20;
        int offset = page * size;

        // 查询总数和列表
        long total = contactMapper.countPublicSea(tenantId, query.getName(), query.getPhone());
        List<Contact> items = contactMapper.selectPublicSeaList(
                tenantId, query.getName(), query.getPhone(), size, offset);

        log.debug("公海客户查询: tenantId={}, total={}, page={}", tenantId, total, page);
        return PageResult.<Contact>builder()
                .items(items)
                .total(total)
                .page(page)
                .size(size)
                .build();
    }

    /**
     * 批量导入客户。
     * <p>
     * 跳过已存在（按 tenantId + phone 去重）的客户，返回成功导入数量。
     *
     * @param tenantId 租户 ID
     * @param request  导入请求
     * @return 成功导入数量
     */
    @Transactional
    public int batchImport(String tenantId, ContactImportRequest request) {
        if (request.getContacts() == null || request.getContacts().isEmpty()) {
            throw new BusinessException("导入列表不能为空");
        }

        // 过滤已存在的客户
        List<Contact> newContacts = new ArrayList<>();
        for (ContactImportRequest.ContactItem item : request.getContacts()) {
            Contact existing = contactMapper.selectByPhone(tenantId, item.getPhone());
            if (existing != null) {
                log.info("客户已存在，跳过: tenantId={}, phone={}", tenantId, item.getPhone());
                continue;
            }
            newContacts.add(Contact.builder()
                    .tenantId(tenantId)
                    .name(item.getName())
                    .phone(item.getPhone())
                    .idCard(item.getIdCard())
                    .address(item.getAddress())
                    .build());
        }

        if (newContacts.isEmpty()) {
            log.info("无新增客户需要导入: tenantId={}", tenantId);
            return 0;
        }

        // 批量插入
        int inserted = contactMapper.batchInsert(newContacts);
        log.info("批量导入客户完成: tenantId={}, 新增={}", tenantId, inserted);
        return inserted;
    }
}
