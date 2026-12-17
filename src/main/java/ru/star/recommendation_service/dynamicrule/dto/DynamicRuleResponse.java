package ru.star.recommendation_service.dynamicrule.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// Ответ API с данными динамического правила.
public record DynamicRuleResponse(
        @JsonProperty("id") String id,
        @JsonProperty("product_name") String productName,
        @JsonProperty("product_id") String productId,
        @JsonProperty("product_text") String productText,
        @JsonProperty("rule") List<RuleQueryDto> rule
) {
}