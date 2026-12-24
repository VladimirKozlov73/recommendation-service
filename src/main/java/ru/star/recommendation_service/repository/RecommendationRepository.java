package ru.star.recommendation_service.repository;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

@Repository
public class RecommendationRepository {

    private final JdbcTemplate jdbcTemplate;

    // по одному кешу на каждый публичный метод
    private final Cache<UserProductKey, Boolean> userOfCache =
            Caffeine.newBuilder().maximumSize(10_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    private final Cache<UserProductKey, Integer> activeUserCache =
            Caffeine.newBuilder().maximumSize(10_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    private final Cache<UserProductKey, BigDecimal> depositSumCache =
            Caffeine.newBuilder().maximumSize(10_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    private final Cache<UserProductKey, BigDecimal> withdrawSumCache =
            Caffeine.newBuilder().maximumSize(10_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    private final Cache<TransactionSumKey, BigDecimal> transactionSumCache =
            Caffeine.newBuilder().maximumSize(10_000).expireAfterWrite(Duration.ofMinutes(10)).build();

    public RecommendationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    //используется новый метод подсчёта
    public boolean userHasProductOfType(UUID userId, String productType) {
        UserProductKey key = new UserProductKey(userId, productType);

        // get(key, функция): взять из кеша или вычислить и сохранить
        return userOfCache.get(key, k -> {
            Integer count = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM transactions t
                    JOIN products p ON p.id = t.product_id
                    WHERE t.user_id = ?
                      AND p.type = ?
                    """,
                    Integer.class,
                    k.userId(),
                    k.productType()
            );
            return count != null && count > 0;
        });
    }

    public int countTransactionsByProductType(UUID userId, String productType) {
        UserProductKey key = new UserProductKey(userId, productType);

        return activeUserCache.get(key, k -> {
            Integer count = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM transactions t
                    JOIN products p ON p.id = t.product_id
                    WHERE t.user_id = ?
                      AND p.type = ?
                    """,
                    Integer.class,
                    k.userId(),
                    k.productType()
            );
            return count == null ? 0 : count;
        });
    }

    public BigDecimal getDepositSum(UUID userId, String productType) {
        UserProductKey key = new UserProductKey(userId, productType);

        return depositSumCache.get(key, k -> {
            BigDecimal sum = jdbcTemplate.queryForObject(
                    """
                    SELECT COALESCE(SUM(t.amount), 0)
                    FROM transactions t
                    JOIN products p ON p.id = t.product_id
                    WHERE t.user_id = ?
                      AND p.type = ?
                      AND t.type = 'DEPOSIT'
                    """,
                    BigDecimal.class,
                    k.userId(),
                    k.productType()
            );
            return sum == null ? BigDecimal.ZERO : sum;
        });
    }

    public BigDecimal getWithdrawSum(UUID userId, String productType) {
        UserProductKey key = new UserProductKey(userId, productType);

        return withdrawSumCache.get(key, k -> {
            BigDecimal sum = jdbcTemplate.queryForObject(
                    """
                    SELECT COALESCE(SUM(t.amount), 0)
                    FROM transactions t
                    JOIN products p ON p.id = t.product_id
                    WHERE t.user_id = ?
                      AND p.type = ?
                      AND t.type = 'WITHDRAW'
                    """,
                    BigDecimal.class,
                    k.userId(),
                    k.productType()
            );
            return sum == null ? BigDecimal.ZERO : sum;
        });
    }

    public BigDecimal getTransactionSum(UUID userId, String productType, String transactionType) {
        TransactionSumKey key = new TransactionSumKey(userId, productType, transactionType);

        return transactionSumCache.get(key, k -> {
            BigDecimal sum = jdbcTemplate.queryForObject(
                    """
                    SELECT COALESCE(SUM(t.amount), 0)
                    FROM transactions t
                    JOIN products p ON p.id = t.product_id
                    WHERE t.user_id = ?
                      AND p.type = ?
                      AND t.type = ?
                    """,
                    BigDecimal.class,
                    k.userId(),
                    k.productType(),
                    k.transactionType()
            );
            return sum == null ? BigDecimal.ZERO : sum;
        });
    }

    // составные ключи кешей
    private record UserProductKey(UUID userId, String productType) {
    }

    private record TransactionSumKey(UUID userId, String productType, String transactionType) {
    }
}