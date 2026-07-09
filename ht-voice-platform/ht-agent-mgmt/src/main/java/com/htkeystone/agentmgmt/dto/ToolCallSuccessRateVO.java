package com.htkeystone.agentmgmt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tool 调用成功率统计结果。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Tool 调用成功率统计")
public class ToolCallSuccessRateVO {

    /** Tool 名称 */
    @Schema(description = "Tool 名称", example = "call_external_api")
    private String toolName;

    /** 统计时间范围内的总调用次数 */
    @Schema(description = "总调用次数", example = "150")
    private Long totalCount;

    /** 成功次数 */
    @Schema(description = "成功次数", example = "142")
    private Long successCount;

    /** 成功率（百分比，保留两位小数） */
    @Schema(description = "成功率（%）", example = "94.67")
    private Double successRate;

    /** 统计起始时间（ISO 8601） */
    @Schema(description = "统计起始时间", example = "2026-06-16T00:00:00Z")
    private String startTime;

    /** 统计结束时间（ISO 8601） */
    @Schema(description = "统计结束时间", example = "2026-06-23T23:59:59Z")
    private String endTime;
}
