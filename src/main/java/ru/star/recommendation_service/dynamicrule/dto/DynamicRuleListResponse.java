package ru.star.recommendation_service.dynamicrule.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// Обёртка для списка правил: JSON-ответ содержит поле data.
public record DynamicRuleListResponse(
        @JsonProperty("data") List<DynamicRuleResponse> data
) {
}
