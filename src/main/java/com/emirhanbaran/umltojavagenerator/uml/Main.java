package com.emirhanbaran.umltojavagenerator.uml;

import com.emirhanbaran.umltojavagenerator.uml.generator.CodeGenerator;
import com.emirhanbaran.umltojavagenerator.uml.generator.JavaCodeGenerator;
import com.emirhanbaran.umltojavagenerator.uml.generator.JavaTypeMapper;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;
import com.emirhanbaran.umltojavagenerator.uml.parser.UmlModelParser;
import com.emirhanbaran.umltojavagenerator.uml.service.GenerationService;
import com.emirhanbaran.umltojavagenerator.uml.validation.AttributeTypeRule;
import com.emirhanbaran.umltojavagenerator.uml.validation.CircularInheritanceRule;
import com.emirhanbaran.umltojavagenerator.uml.validation.ValidationEngine;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {

        UmlModelParser parser = new UmlModelParser();

        ValidationEngine validator =
                new ValidationEngine(
                        List.of(new AttributeTypeRule(), new CircularInheritanceRule())
                );

        CodeGenerator generator =
                new JavaCodeGenerator(
                        new JavaTypeMapper()
                );

        GenerationService service =
                new GenerationService(
                        validator,
                        generator
                );

        UmlModel model;

        try (InputStream input = Main.class
                .getResourceAsStream("/vehicle-model.xml")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Model file not found"
                );
            }

            model = parser.parse(input);
        }

        Map<String, String> files =
                service.generate(model);

        Path outputDirectory = Path.of("generated");

        Files.createDirectories(outputDirectory);

        for (var file : files.entrySet()) {

            Path path = outputDirectory.resolve(file.getKey());

            Files.writeString(path, file.getValue());

            System.out.println(
                    "Generated: " + path
            );
        }
    }
}
