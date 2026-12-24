package ru.star.recommendation_service.service;

import org.springframework.stereotype.Service;
import ru.star.recommendation_service.dynamicrule.engine.DynamicRuleEvaluationService;
import ru.star.recommendation_service.dynamicrule.repository.DynamicRuleRepository;
import ru.star.recommendation_service.dto.RecommendationDto;
import ru.star.recommendation_service.dto.UserRecommendationsDto;
import ru.star.recommendation_service.rules.RecommendationRuleSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RecommendationService {

    private final List<RecommendationRuleSet> rules;
    private final DynamicRuleRepository dynamicRuleRepository;
    private final DynamicRuleEvaluationService dynamicRuleEvaluationService;

    public RecommendationService(
            List<RecommendationRuleSet> rules,
            DynamicRuleRepository dynamicRuleRepository,
            DynamicRuleEvaluationService dynamicRuleEvaluationService
    ) {
        this.rules = rules;
        this.dynamicRuleRepository = dynamicRuleRepository;
        this.dynamicRuleEvaluationService = dynamicRuleEvaluationService;
    }

    public UserRecommendationsDto getRecommendations(UUID userId) {
        List<RecommendationDto> result = new ArrayList<>();

        // фиксированные правила
        rules.stream()
                .map(rule -> rule.check(userId))
                .flatMap(Optional::stream)
                .forEach(result::add);

        // динамические правила из PostgreSQL
        dynamicRuleRepository.findAll().stream()
                .filter(rule -> dynamicRuleEvaluationService.matches(userId, rule))
                .map(rule -> new RecommendationDto(
                        rule.getProductId(),
                        rule.getProductName(),
                        rule.getProductText()
                ))
                .forEach(result::add);

        return new UserRecommendationsDto(
                userId.toString(),
                result.stream().distinct().toList()
        );
    }
}