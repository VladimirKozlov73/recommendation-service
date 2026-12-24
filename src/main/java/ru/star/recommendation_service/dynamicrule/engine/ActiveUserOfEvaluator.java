package ru.star.recommendation_service.dynamicrule.engine;

import org.springframework.stereotype.Component;
import ru.star.recommendation_service.dynamicrule.model.QueryType;
import ru.star.recommendation_service.repository.RecommendationRepository;

import java.util.List;
import java.util.UUID;

@Component
public class ActiveUserOfEvaluator implements RuleQueryEvaluator {

    private static final int MIN_TRANSACTIONS = 5;

    private final RecommendationRepository repository;

    public ActiveUserOfEvaluator(RecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    public QueryType getType() {
        return QueryType.ACTIVE_USER_OF;
    }

    @Override
    public boolean evaluate(UUID userId, List<String> arguments) {
        int count = repository.countTransactionsByProductType(
                userId,
                arguments.get(0)
        );
        return count >= MIN_TRANSACTIONS;
    }
}