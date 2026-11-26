package com.emirhanbaran.umltojavagenerator.uml.service;

import com.emirhanbaran.umltojavagenerator.uml.exception.CodeGenerationException;
import com.emirhanbaran.umltojavagenerator.uml.generator.CodeGenerator;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlClass;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;
import com.emirhanbaran.umltojavagenerator.uml.validation.ValidationEngine;
import com.emirhanbaran.umltojavagenerator.uml.validation.ValidationIssue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GenerationService {

    private final ValidationEngine validator;
    private final CodeGenerator generator;

    public GenerationService(
            ValidationEngine validator,
            CodeGenerator generator) {

        this.validator = validator;
        this.generator = generator;
    }

    public Map<String, String> generate(UmlModel model) {

        List<ValidationIssue> issues =
                validator.validate(model);

        if (!issues.isEmpty()) {

            throw new CodeGenerationException(
                    "Model validation failed: " + issues
            );
        }

        Map<String, String> generatedFiles =
                new LinkedHashMap<>();

        for (UmlClass umlClass : model.classes()) {

            String fileName = umlClass.name() + ".java";

            if (generatedFiles.containsKey(fileName)) {
                throw new CodeGenerationException(
                        "Duplicate class: " + umlClass.name()
                );
            }

            generatedFiles.put(
                    fileName,
                    generator.generate(umlClass)
            );
        }

        return generatedFiles;
    }
}
