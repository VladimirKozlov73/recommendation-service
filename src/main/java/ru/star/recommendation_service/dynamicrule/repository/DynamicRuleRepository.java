package ru.star.recommendation_service.dynamicrule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.star.recommendation_service.dynamicrule.entity.DynamicRule;

import java.util.UUID;

// Репозиторий правил. ID правила имеет тип UUID.
public interface DynamicRuleRepository extends JpaRepository<DynamicRule, UUID> {
}
