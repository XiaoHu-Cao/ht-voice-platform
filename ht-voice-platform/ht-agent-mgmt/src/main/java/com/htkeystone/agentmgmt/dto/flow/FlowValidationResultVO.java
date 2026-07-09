package com.htkeystone.agentmgmt.dto.flow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 流程校验结果。
 *
 * @author Xiaohu
 */
@Data
@Builder
@Schema(description = "流程校验结果")
public class FlowValidationResultVO {

    @Schema(description = "是否通过")
    private boolean valid;

    @Schema(description = "错误列表")
    private List<String> errors;

    @Schema(description = "编译预览（校验通过时可选返回）")
    private Map<String, Object> compiledPreview;
}
