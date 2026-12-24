package ru.star.recommendation_service.dynamicrule.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.star.recommendation_service.dynamicrule.dto.DynamicRuleListResponse;
import ru.star.recommendation_service.dynamicrule.dto.DynamicRuleRequest;
import ru.star.recommendation_service.dynamicrule.dto.DynamicRuleResponse;
import ru.star.recommendation_service.dynamicrule.service.DynamicRuleService;

import java.util.UUID;

@Tag(name = "Rules", description = "Динамические правила рекомендаций")
@RestController
@RequestMapping("/rule")
public class RuleController {

    private final DynamicRuleService service;

    public RuleController(DynamicRuleService service) {
        this.service = service;
    }

    @Operation(summary = "Создать динамическое правило")
    @PostMapping
    public DynamicRuleResponse create(
            @Valid @RequestBody DynamicRuleRequest request
    ) {
        return service.create(request);
    }

    @Operation(summary = "Получить все динамические правила")
    @GetMapping
    public DynamicRuleListResponse getAll() {
        return new DynamicRuleListResponse(service.getAll());
    }

    @Operation(summary = "Удалить правило по id")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.deleteById(id);
    }
}