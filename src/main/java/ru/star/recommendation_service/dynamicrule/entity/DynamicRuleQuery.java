package ru.star.recommendation_service.dynamicrule.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.star.recommendation_service.dynamicrule.model.QueryType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "dynamic_rule_queries")
@Getter
@Setter
@NoArgsConstructor
public class DynamicRuleQuery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QueryType query;

    // Аргументы запроса хранятся отдельной таблицей с сохранением порядка.
    // Порядок аргументов хранится в колонке arg_order.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "dynamic_rule_query_arguments",
            joinColumns = @JoinColumn(name = "query_id")
    )
    @OrderColumn(name = "arg_order")
    @Column(name = "argument", nullable = false)
    private List<String> arguments = new ArrayList<>();

    @Column(nullable = false)
    private boolean negate;

    // порядок запроса внутри правила, колонка query_order из Liquibase
    @Column(name = "query_order", nullable = false)
    private int queryOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private DynamicRule rule;
}