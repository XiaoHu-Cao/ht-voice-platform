package com.htkeystone.contact.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公海客户查询条件 DTO。
 * <p>
 * 公海客户即未分配催收员的客户，支持按姓名、手机号筛选。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "公海客户查询条件")
public class PublicSeaQuery {

    @Schema(description = "客户姓名模糊搜索", example = "张三")
    private String name;

    @Schema(description = "手机号码", example = "13800138000")
    private String phone;

    @Schema(description = "页码，从 0 开始", example = "0")
    @Builder.Default
    private Integer page = 0;

    @Schema(description = "每页条数", example = "20")
    @Builder.Default
    private Integer size = 20;
}
