package com.htkeystone.compliance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 拨号前合规检查请求体。
 * <p>
 * 包含被叫号码、租户 ID 及可选的时段信息。
 * 由 ht-campaign 或 ht-call-control 在发起呼叫前调用。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "拨号前合规检查请求体")
public class PreDialCheckRequest {

    @Schema(description = "被叫号码（手机号/座机号）", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String phone;

    @Schema(description = "租户 ID（可选，优先使用请求头 X-Tenant-Id）", example = "tenant_001")
    private String tenantId;

    @Schema(description = "请求拨号时间（ISO 8601 格式，如 2024-01-15T14:30:00+08:00），不传则使用当前时间", example = "2024-01-15T14:30:00+08:00")
    private String requestTime;

    @Schema(description = "禁呼时段开始时间（HH:mm 格式），不传则使用默认 09:00", example = "09:00")
    private String timeRangeStart;

    @Schema(description = "禁呼时段结束时间（HH:mm 格式），不传则使用默认 20:00", example = "20:00")
    private String timeRangeEnd;
}
