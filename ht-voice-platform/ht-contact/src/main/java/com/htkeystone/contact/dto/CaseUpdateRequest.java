package com.htkeystone.contact.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 案件更新请求 DTO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案件更新请求")
public class CaseUpdateRequest {

    @Schema(description = "案件状态", example = "IN_PROGRESS")
    private String status;

    @Schema(description = "本金金额")
    private BigDecimal principalAmount;

    @Schema(description = "利息金额")
    private BigDecimal interestAmount;

    @Schema(description = "罚息/违约金金额")
    private BigDecimal penaltyAmount;

    @Schema(description = "逾期天数")
    private Integer overdueDays;

    @Schema(description = " assigned 催收员 ID")
    private String assignedCollectorId;

    @Schema(description = "备注")
    private String remark;
}
