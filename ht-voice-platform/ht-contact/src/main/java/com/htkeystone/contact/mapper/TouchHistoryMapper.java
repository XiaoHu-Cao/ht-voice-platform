package com.htkeystone.contact.mapper;

import com.htkeystone.contact.entity.TouchHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 触达历史 Mapper（SQL 见 XML）。
 *
 * @author Xiaohu
 */
@Mapper
public interface TouchHistoryMapper {

    /**
     * 按案件 ID 查询触达历史，按触达时间降序。
     *
     * @param caseId 案件 ID
     * @param limit  返回条数上限
     * @return 触达历史列表
     */
    List<TouchHistory> selectByCaseId(@Param("caseId") Long caseId, @Param("limit") int limit);

    /**
     * 插入触达历史记录。
     *
     * @param touchHistory 触达历史实体
     * @return 影响行数
     */
    int insert(TouchHistory touchHistory);
}
