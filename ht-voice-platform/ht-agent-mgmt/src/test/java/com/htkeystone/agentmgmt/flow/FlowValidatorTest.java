package com.htkeystone.agentmgmt.flow;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * FlowValidator 单元测试。
 *
 * @author Xiaohu
 */
class FlowValidatorTest {

    private final FlowValidator validator = new FlowValidator();

    @Test
    void shouldValidateLostContactRepairTemplate() {
        List<String> errors = validator.validate(FlowToolCatalog.lostContactRepairTemplate());
        assertTrue(errors.isEmpty(), () -> String.join("; ", errors));
    }

    @Test
    void shouldRejectMissingStart() {
        var broken = new java.util.LinkedHashMap<>(FlowToolCatalog.lostContactRepairTemplate());
        broken.put("nodes", List.of(Map.of("id", "end", "type", "END")));
        List<String> errors = validator.validate(broken);
        assertFalse(errors.isEmpty());
    }
}
