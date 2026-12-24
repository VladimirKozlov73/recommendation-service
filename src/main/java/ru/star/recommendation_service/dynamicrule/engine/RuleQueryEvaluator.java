package ru.star.recommendation_service.dynamicrule.engine;

import ru.star.recommendation_service.dynamicrule.model.QueryType;

import java.util.List;
import java.util.UUID;

public interface RuleQueryEvaluator {

    QueryType getType();

    boolean evaluate(UUID userId, List<String> arguments);
}
