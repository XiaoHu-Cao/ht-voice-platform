package com.htkeystone.compliance.service;

import com.htkeystone.compliance.dto.PreDialCheckRequest;
import com.htkeystone.compliance.dto.PreDialCheckResult;
import com.htkeystone.compliance.entity.Blacklist;
import com.htkeystone.compliance.entity.CallFrequencyLimit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 合规引擎核心服务。
 * <p>
 * 封装拨号前合规检查的完整逻辑：禁呼时段、频次限制、黑名单校验。
 * 由 {@link com.htkeystone.compliance.controller.ComplianceController} 调用。
 *
 * @author Xiaohu
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplianceService {

    /** 默认禁呼时段开始时间（09:00） */
    private static final LocalTime DEFAULT_TIME_RANGE_START = LocalTime.of(9, 0);

    /** 默认禁呼时段结束时间（20:00） */
    private static final LocalTime DEFAULT_TIME_RANGE_END = LocalTime.of(20, 0);

    /** 时间格式：HH:mm */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final BlacklistService blacklistService;
    private final FrequencyLimitService frequencyLimitService;

    /**
     * 执行拨号前合规检查。
     * <p>
     * 依次检查：
     * <ol>
     *   <li>禁呼时段（根据请求中的 time_range 或默认 09:00-20:00）</li>
     *   <li>呼叫频次（查询 call_frequency_limits，统计该号码今日/本周已呼叫次数）</li>
     *   <li>黑名单（查询 blacklist 表）</li>
     * </ol>
     * 任一检查不通过则拒绝拨号，并返回被拦截的规则类型列表。
     *
     * @param request  拨号前检查请求
     * @param tenantId 租户 ID（从请求头 X-Tenant-Id 获取，优先级高于请求体）
     * @return 检查结果
     */
    @Transactional(readOnly = true)
    public PreDialCheckResult preDialCheck(PreDialCheckRequest request, String tenantId) {
        log.info("执行拨号前合规检查: phone={}, tenantId={}", request.getPhone(), tenantId);

        // 确定实际使用的租户 ID（请求头优先）
        String effectiveTenantId = (tenantId != null && !tenantId.isBlank()) 
                ? tenantId 
                : request.getTenantId();

        if (effectiveTenantId == null || effectiveTenantId.isBlank()) {
            log.warn("拨号前合规检查缺少租户 ID，默认拒绝: phone={}", request.getPhone());
            return PreDialCheckResult.builder()
                    .allowed(false)
                    .reason("缺少租户 ID，无法执行合规检查")
                    .blockedBy(List.of("TENANT_ID_MISSING"))
                    .build();
        }

        List<String> blockedBy = new ArrayList<>();
        List<String> reasons = new ArrayList<>();

        // 1. 检查禁呼时段
        if (isInRestrictedTime(request)) {
            blockedBy.add("TIME_RESTRICT");
            reasons.add("当前时间处于禁呼时段");
        }

        // 2. 检查黑名单
        Blacklist blacklist = blacklistService.checkBlacklist(effectiveTenantId, request.getPhone());
        if (blacklist != null) {
            blockedBy.add("BLACKLIST");
            reasons.add("号码在黑名单中：" + blacklist.getReason());
        }

        // 3. 检查呼叫频次
        CallFrequencyLimit frequencyLimit = frequencyLimitService.findByTenantId(effectiveTenantId);
        if (frequencyLimit != null && frequencyLimitService.isOverFrequency(effectiveTenantId, request.getPhone(), frequencyLimit)) {
            blockedBy.add("FREQUENCY");
            reasons.add("呼叫频次超出限制");
        }

        // 构建结果
        boolean allowed = blockedBy.isEmpty();
        String reason = allowed ? "" : String.join("; ", reasons);

        PreDialCheckResult result = PreDialCheckResult.builder()
                .allowed(allowed)
                .reason(reason)
                .blockedBy(blockedBy)
                .build();

        log.info("拨号前合规检查完成: phone={}, tenantId={}, allowed={}, blockedBy={}", 
                 request.getPhone(), effectiveTenantId, allowed, blockedBy);

        return result;
    }

    /**
     * 判断请求时间是否处于禁呼时段。
     * <p>
     * 禁呼时段定义为：不在 [timeRangeStart, timeRangeEnd] 范围内的时间。
     * 例如默认 09:00-20:00，则 21:00 或 08:00 均为禁呼时段。
     *
     * @param request 拨号前检查请求
     * @return 是否处于禁呼时段
     */
    private boolean isInRestrictedTime(PreDialCheckRequest request) {
        // 解析请求时间，若未提供则使用当前时间
        OffsetDateTime requestTime;
        if (request.getRequestTime() != null && !request.getRequestTime().isBlank()) {
            try {
                requestTime = OffsetDateTime.parse(request.getRequestTime());
            } catch (DateTimeParseException e) {
                log.warn("解析请求时间失败，使用当前时间: requestTime={}", request.getRequestTime());
                requestTime = OffsetDateTime.now();
            }
        } else {
            requestTime = OffsetDateTime.now();
        }

        // 解析禁呼时段，若未提供则使用默认值
        LocalTime timeRangeStart = parseTime(request.getTimeRangeStart(), DEFAULT_TIME_RANGE_START);
        LocalTime timeRangeEnd = parseTime(request.getTimeRangeEnd(), DEFAULT_TIME_RANGE_END);

        LocalTime currentTime = requestTime.toLocalTime();

        // 判断当前时间是否在禁呼时段外（即不允许拨号的时间）
        boolean isRestricted = currentTime.isBefore(timeRangeStart) || currentTime.isAfter(timeRangeEnd);

        if (isRestricted) {
            log.debug("当前时间处于禁呼时段: currentTime={}, timeRange=[{}, {}]", 
                      currentTime, timeRangeStart, timeRangeEnd);
        }

        return isRestricted;
    }

    /**
     * 解析时间字符串，若解析失败则使用默认值。
     *
     * @param timeStr      时间字符串（HH:mm 格式）
     * @param defaultTime  默认时间
     * @return 解析后的时间
     */
    private LocalTime parseTime(String timeStr, LocalTime defaultTime) {
        if (timeStr == null || timeStr.isBlank()) {
            return defaultTime;
        }
        try {
            return LocalTime.parse(timeStr, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("解析时间失败，使用默认值: timeStr={}, default={}", timeStr, defaultTime);
            return defaultTime;
        }
    }
}
