package ru.star.recommendation_service.dynamicrule.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Сущность динамического правила рекомендации.
@Entity
@Table(name = "dynamic_rules")
@Getter
@Setter
@NoArgsConstructor
public class DynamicRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "product_text", nullable = false, columnDefinition = "TEXT")
    private String productText;

    // Коллекция запросов, которые должны выполниться все вместе.
    // Запросы сохраняются и удаляются вместе с правилом.
    // Порядок задаёт поле queryOrder в DynamicRuleQuery (колонка query_order).
    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("queryOrder ASC")
    private List<DynamicRuleQuery> queries = new ArrayList<>();

    public void addQuery(DynamicRuleQuery query) {
        query.setRule(this);
        query.setQueryOrder(queries.size());
        queries.add(query);
    }
}