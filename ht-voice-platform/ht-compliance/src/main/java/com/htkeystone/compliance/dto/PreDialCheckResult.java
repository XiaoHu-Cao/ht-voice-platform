package com.htkeystone.compliance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 拨号前合规检查结果。
 * <p>
 * 包含是否允许拨号、拒绝原因及被拦截的规则列表。
 * 由 {@link com.htkeystone.compliance.service.ComplianceService} 返回。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "拨号前合规检查结果")
public class PreDialCheckResult {

    @Schema(description = "是否允许拨号：true=允许，false=拒绝", example = "true")
    private boolean allowed;

    @Schema(description = "拒绝原因（allowed=false 时有值）", example = "")
    private String reason;

    @Schema(description = "被拦截的规则类型列表，如 [\"BLACKLIST\", \"TIME_RESTRICT\", \"FREQUENCY\"]", example = "[]")
    private List<String> blockedBy;
}
