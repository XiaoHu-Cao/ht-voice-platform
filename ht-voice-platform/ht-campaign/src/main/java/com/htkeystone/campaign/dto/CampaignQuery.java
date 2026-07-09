package com.htkeystone.campaign.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 外呼任务分页查询参数。
 *
 * @author Xiaohu
 */
@Data
@Schema(description = "外呼任务分页查询参数")
public class CampaignQuery {

    @Schema(description = "任务状态：CREATED / RUNNING / PAUSED / COMPLETED / CANCELLED")
    private String status;

    @Schema(description = "任务名称（模糊搜索）")
    private String name;

    @Schema(description = "页码，从 0 开始", example = "0")
    private int page = 0;

    @Schema(description = "每页条数", example = "20")
    private int size = 20;
}
