package ru.star.recommendation_service.dynamicrule.engine;

import org.springframework.stereotype.Component;
import ru.star.recommendation_service.dynamicrule.model.QueryType;
import ru.star.recommendation_service.repository.RecommendationRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
public class TransactionSumCompareEvaluator implements RuleQueryEvaluator {

    private final RecommendationRepository repository;

    public TransactionSumCompareEvaluator(RecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    public QueryType getType() {
        return QueryType.TRANSACTION_SUM_COMPARE;
    }

    @Override
    public boolean evaluate(UUID userId, List<String> arguments) {
        String productType = arguments.get(0);
        String transactionType = arguments.get(1);
        String operator = arguments.get(2);
        BigDecimal constant = new BigDecimal(arguments.get(3));

        BigDecimal sum = repository.getTransactionSum(
                userId,
                productType,
                transactionType
        );

        return ComparisonOperator.from(operator).compare(sum, constant);
    }
}