package com.htkeystone.common.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 API 响应体。
 * <p>
 * 固定 JSON 结构：{@code {"code": 200, "msg": "操作成功", "data": object}}。
 * 成功时 {@code code=200}；失败时 {@code code≠200}。
 * {@code msg} 未指定时：成功默认「操作成功」，失败默认「操作失败」。
 *
 * @author Xiaohu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
@Schema(description = "统一响应包装：code / msg / data")
public class ApiResponse<T> {

    /** 成功业务码 */
    public static final int SUCCESS_CODE = 200;

    /** 成功默认提示 */
    public static final String DEFAULT_SUCCESS_MSG = "操作成功";

    /** 失败默认提示 */
    public static final String DEFAULT_FAIL_MSG = "操作失败";

    @Schema(description = "业务码，200 表示成功", example = "200")
    private int code;

    @Schema(description = "提示信息，未指定时成功为「操作成功」、失败为「操作失败」", example = "操作成功")
    private String msg;

    @Schema(description = "业务数据")
    private T data;

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder()
                .code(SUCCESS_CODE)
                .msg(DEFAULT_SUCCESS_MSG)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> ok(T data, String msg) {
        return ApiResponse.<T>builder()
                .code(SUCCESS_CODE)
                .msg(resolveMsg(msg, DEFAULT_SUCCESS_MSG))
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> fail(int code) {
        return fail(code, DEFAULT_FAIL_MSG);
    }

    public static <T> ApiResponse<T> fail(int code, String msg) {
        return ApiResponse.<T>builder()
                .code(code)
                .msg(resolveMsg(msg, DEFAULT_FAIL_MSG))
                .build();
    }

    private static String resolveMsg(String msg, String defaultMsg) {
        return (msg == null || msg.isBlank()) ? defaultMsg : msg;
    }
}
