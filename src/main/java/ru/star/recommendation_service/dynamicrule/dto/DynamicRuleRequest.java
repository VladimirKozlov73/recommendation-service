package ru.star.recommendation_service.dynamicrule.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

// Входящий JSON для создания динамического правила.
public record DynamicRuleRequest(
        @JsonProperty("product_name")
        @NotBlank
        String productName,

        @JsonProperty("product_id")
        @NotBlank
        String productId,

        @JsonProperty("product_text")
        @NotBlank
        String productText,

        @JsonProperty("rule")
        @NotEmpty
        List<@Valid RuleQueryDto> rule
) {
}
