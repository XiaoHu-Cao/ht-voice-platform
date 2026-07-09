package com.htkeystone.campaign.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量导入案件请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "批量导入案件到外呼任务请求")
public class CampaignCaseImportRequest {

    @Schema(description = "案件 ID 列表（来自 ht-contact）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "案件列表不能为空")
    private List<String> caseIds;
}
