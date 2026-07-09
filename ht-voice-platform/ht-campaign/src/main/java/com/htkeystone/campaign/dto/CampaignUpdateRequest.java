package com.htkeystone.campaign.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalTime;

/**
 * 更新外呼任务请求。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "更新外呼任务请求")
public class CampaignUpdateRequest {

    @Schema(description = "任务名称", example = "2026年6月催收批次A-修改")
    @Size(max = 128, message = "任务名称最长 128 字符")
    private String name;

    @Schema(description = "关联智能体 ID")
    private String agentId;

    @Schema(description = "最大并发外呼数")
    @Min(value = 1, message = "并发数最小为 1")
    @Max(value = 100, message = "并发数最大为 100")
    private Integer concurrency;

    @Schema(description = "失败后最大重呼次数")
    @Min(value = 0, message = "重呼次数不能为负数")
    @Max(value = 10, message = "重呼次数最大为 10")
    private Integer retryCount;

    @Schema(description = "允许外呼的起始时间（HH:mm）")
    private LocalTime timeRangeStart;

    @Schema(description = "允许外呼的结束时间（HH:mm）")
    private LocalTime timeRangeEnd;
}
