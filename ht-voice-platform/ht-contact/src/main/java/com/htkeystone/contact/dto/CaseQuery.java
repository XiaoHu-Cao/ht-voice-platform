package com.htkeystone.contact.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 案件查询条件 DTO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案件查询条件")
public class CaseQuery {

    @Schema(description = "案件状态：PENDING / IN_PROGRESS / RESOLVED / CLOSED", example = "PENDING")
    private String status;

    @Schema(description = "债务人姓名模糊搜索", example = "张三")
    private String debtorName;

    @Schema(description = "合同编号", example = "HT-2024-001")
    private String contractNo;

    @Schema(description = "产品类型", example = "信用卡")
    private String productType;

    @Schema(description = "页码，从 0 开始", example = "0")
    @Builder.Default
    private Integer page = 0;

    @Schema(description = "每页条数", example = "20")
    @Builder.Default
    private Integer size = 20;
}
