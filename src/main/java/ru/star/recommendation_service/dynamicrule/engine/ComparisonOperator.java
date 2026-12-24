package ru.star.recommendation_service.dynamicrule.engine;

import java.math.BigDecimal;
import java.util.Arrays;

public enum ComparisonOperator {

    GT(">") {
        @Override
        public boolean compare(BigDecimal left, BigDecimal right) {
            return left.compareTo(right) > 0;
        }
    },
    LT("<") {
        @Override
        public boolean compare(BigDecimal left, BigDecimal right) {
            return left.compareTo(right) < 0;
        }
    },
    EQ("=") {
        @Override
        public boolean compare(BigDecimal left, BigDecimal right) {
            return left.compareTo(right) == 0;
        }
    },
    GE(">=") {
        @Override
        public boolean compare(BigDecimal left, BigDecimal right) {
            return left.compareTo(right) >= 0;
        }
    },
    LE("<=") {
        @Override
        public boolean compare(BigDecimal left, BigDecimal right) {
            return left.compareTo(right) <= 0;
        }
    };

    private final String symbol;

    ComparisonOperator(String symbol) {
        this.symbol = symbol;
    }

    public abstract boolean compare(BigDecimal left, BigDecimal right);

    public static ComparisonOperator from(String symbol) {
        return Arrays.stream(values())
                .filter(operator -> operator.symbol.equals(symbol))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown comparison operator: " + symbol
                ));
    }
}