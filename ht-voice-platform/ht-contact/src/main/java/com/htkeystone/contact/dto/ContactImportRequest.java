package com.htkeystone.contact.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 批量导入客户请求 DTO。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "批量导入客户请求")
public class ContactImportRequest {

    @Schema(description = "待导入客户列表")
    private List<ContactItem> contacts;

    /**
     * 单个客户导入项。
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "客户导入项")
    public static class ContactItem {

        @Schema(description = "客户姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
        @NotBlank(message = "客户姓名不能为空")
        private String name;

        @Schema(description = "手机号码", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
        @NotBlank(message = "手机号码不能为空")
        private String phone;

        @Schema(description = "身份证号", example = "110101199001011234")
        private String idCard;

        @Schema(description = "联系地址", example = "北京市朝阳区xxx路xxx号")
        private String address;
    }
}
