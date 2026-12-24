package ru.star.recommendation_service.dynamicrule.engine;

import org.springframework.stereotype.Component;
import ru.star.recommendation_service.dynamicrule.model.QueryType;
import ru.star.recommendation_service.repository.RecommendationRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
public class TransactionSumCompareDepositWithdrawEvaluator
        implements RuleQueryEvaluator {

    private final RecommendationRepository repository;

    public TransactionSumCompareDepositWithdrawEvaluator(
            RecommendationRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public QueryType getType() {
        return QueryType.TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW;
    }

    @Override
    public boolean evaluate(UUID userId, List<String> arguments) {
        String productType = arguments.get(0);
        String operator = arguments.get(1);

        BigDecimal deposit = repository.getDepositSum(userId, productType);
        BigDecimal withdraw = repository.getWithdrawSum(userId, productType);

        return ComparisonOperator.from(operator).compare(deposit, withdraw);
    }
}