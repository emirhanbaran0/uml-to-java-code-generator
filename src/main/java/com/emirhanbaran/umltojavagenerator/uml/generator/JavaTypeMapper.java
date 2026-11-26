package com.emirhanbaran.umltojavagenerator.uml.generator;

import com.emirhanbaran.umltojavagenerator.uml.exception.CodeGenerationException;

import java.util.Map;

public class JavaTypeMapper {

    private static final Map<String, String> TYPES =
            Map.of(
                    "Integer", "int",
                    "Real", "double",
                    "Boolean", "boolean",
                    "String", "String"
            );

    public String map(String umlType) {

        if (umlType == null || umlType.isBlank()) {
            throw new CodeGenerationException(
                    "Missing UML type"
            );
        }

        String javaType = TYPES.get(umlType);

        if (javaType == null) {
            throw new CodeGenerationException(
                    "Unsupported UML type: " + umlType
            );
        }

        return javaType;
    }
}
