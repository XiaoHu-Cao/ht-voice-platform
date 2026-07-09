package com.htkeystone.contact.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 案件创建请求 DTO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案件创建请求")
public class CaseCreateRequest {

    @Schema(description = "关联客户 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "客户 ID 不能为空")
    private Long contactId;

    @Schema(description = "债务人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "债务人姓名不能为空")
    private String debtorName;

    @Schema(description = "本金金额", example = "10000.00")
    private BigDecimal principalAmount;

    @Schema(description = "利息金额", example = "1500.00")
    private BigDecimal interestAmount;

    @Schema(description = "罚息/违约金金额", example = "500.00")
    private BigDecimal penaltyAmount;

    @Schema(description = "逾期天数", example = "45")
    private Integer overdueDays;

    @Schema(description = "产品类型", example = "信用卡")
    private String productType;

    @Schema(description = "合同编号", example = "HT-2024-001")
    private String contractNo;

    @Schema(description = " assigned 催收员 ID")
    private String assignedCollectorId;
}
