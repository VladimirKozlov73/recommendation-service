package ru.star.recommendation_service.dynamicrule.engine;

import org.springframework.stereotype.Component;
import ru.star.recommendation_service.dynamicrule.model.QueryType;
import ru.star.recommendation_service.repository.RecommendationRepository;

import java.util.List;
import java.util.UUID;

@Component
public class UserOfEvaluator implements RuleQueryEvaluator {

    private final RecommendationRepository repository;

    public UserOfEvaluator(RecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    public QueryType getType() {
        return QueryType.USER_OF;
    }

    @Override
    public boolean evaluate(UUID userId, List<String> arguments) {
        return repository.userHasProductOfType(userId, arguments.get(0));
    }
}