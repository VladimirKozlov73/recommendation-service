package ru.star.recommendation_service.dynamicrule.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.star.recommendation_service.dynamicrule.dto.DynamicRuleRequest;
import ru.star.recommendation_service.dynamicrule.dto.DynamicRuleResponse;
import ru.star.recommendation_service.dynamicrule.dto.RuleQueryDto;
import ru.star.recommendation_service.dynamicrule.entity.DynamicRule;
import ru.star.recommendation_service.dynamicrule.entity.DynamicRuleQuery;
import ru.star.recommendation_service.dynamicrule.repository.DynamicRuleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DynamicRuleService {

    private final DynamicRuleRepository repository;

    public DynamicRuleService(DynamicRuleRepository repository) {
        this.repository = repository;
    }

    public DynamicRuleResponse create(DynamicRuleRequest request) {
        request.rule().forEach(this::validateQuery);

        DynamicRule rule = new DynamicRule();
        rule.setProductName(request.productName());
        rule.setProductId(request.productId());
        rule.setProductText(request.productText());

        request.rule().forEach(query -> rule.addQuery(toEntity(query)));

        return toResponse(repository.save(rule));
    }

    @Transactional(readOnly = true)
    public List<DynamicRuleResponse> getAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // удаление выполняется по UUID правила
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    private DynamicRuleQuery toEntity(RuleQueryDto dto) {
        DynamicRuleQuery query = new DynamicRuleQuery();
        query.setQuery(dto.query());
        query.setArguments(new ArrayList<>(dto.arguments()));
        query.setNegate(dto.negate());
        return query;
    }

    private void validateQuery(RuleQueryDto query) {
        int expectedArguments = switch (query.query()) {
            case USER_OF, ACTIVE_USER_OF -> 1;
            case TRANSACTION_SUM_COMPARE -> 4;
            case TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW -> 2;
        };

        if (query.arguments().size() != expectedArguments) {
            throw new IllegalArgumentException(
                    "For " + query.query() + " expected "
                            + expectedArguments + " arguments"
            );
        }
    }

    private DynamicRuleResponse toResponse(DynamicRule rule) {
        List<RuleQueryDto> queries = rule.getQueries().stream()
                .map(query -> new RuleQueryDto(
                        query.getQuery(),
                        List.copyOf(query.getArguments()),
                        query.isNegate()
                ))
                .toList();

        return new DynamicRuleResponse(
                rule.getId().toString(),
                rule.getProductName(),
                rule.getProductId(),
                rule.getProductText(),
                queries
        );
    }
}