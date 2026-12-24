package ru.star.recommendation_service.dynamicrule.engine;

import org.springframework.stereotype.Service;
import ru.star.recommendation_service.dynamicrule.entity.DynamicRule;
import ru.star.recommendation_service.dynamicrule.entity.DynamicRuleQuery;
import ru.star.recommendation_service.dynamicrule.model.QueryType;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DynamicRuleEvaluationService {

    private final Map<QueryType, RuleQueryEvaluator> evaluators;

    public DynamicRuleEvaluationService(List<RuleQueryEvaluator> evaluators) {
        this.evaluators = evaluators.stream()
                .collect(Collectors.toMap(
                        RuleQueryEvaluator::getType,
                        Function.identity()
                ));
    }

    public boolean matches(UUID userId, DynamicRule rule) {
        return rule.getQueries().stream()
                .allMatch(query -> evaluate(userId, query));
    }

    private boolean evaluate(UUID userId, DynamicRuleQuery query) {
        RuleQueryEvaluator evaluator = evaluators.get(query.getQuery());

        if (evaluator == null) {
            throw new IllegalStateException(
                    "No evaluator for query type: " + query.getQuery()
            );
        }

        boolean result = evaluator.evaluate(userId, query.getArguments());

        return query.isNegate() ? !result : result;
    }
}