package com.emirhanbaran.umltojavagenerator.uml.validation;

public record ValidationIssue(
        String ruleId,
        String element,
        String message
) {}
