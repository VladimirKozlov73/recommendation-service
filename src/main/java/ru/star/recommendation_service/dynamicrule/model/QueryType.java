package ru.star.recommendation_service.dynamicrule.model;

// Типы запросов, которые поддерживает динамическое правило.
public enum QueryType {
    USER_OF,
    ACTIVE_USER_OF,
    TRANSACTION_SUM_COMPARE,
    TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW
}
