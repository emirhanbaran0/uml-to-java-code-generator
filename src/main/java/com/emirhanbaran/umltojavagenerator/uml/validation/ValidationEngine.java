package com.emirhanbaran.umltojavagenerator.uml.validation;

import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;

import java.util.List;


public class ValidationEngine {

    private final List<ValidationRule> rules;

    public ValidationEngine(List<ValidationRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public List<ValidationIssue> validate(UmlModel model) {

        return rules.stream()
                .flatMap(rule ->
                        rule.validate(model).stream()
                )
                .toList();
    }
}
