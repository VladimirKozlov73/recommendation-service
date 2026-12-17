package ru.star.recommendation_service.dynamicrule.dto;

import jakarta.validation.constraints.NotNull;
import ru.star.recommendation_service.dynamicrule.model.QueryType;

import java.util.List;

// DTO одного запроса внутри правила.
public record RuleQueryDto(
        @NotNull QueryType query,
        @NotNull List<String> arguments,
        boolean negate
) {
}