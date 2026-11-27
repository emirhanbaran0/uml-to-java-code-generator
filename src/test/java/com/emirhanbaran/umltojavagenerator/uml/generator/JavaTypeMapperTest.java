package com.emirhanbaran.umltojavagenerator.uml.generator;

import com.emirhanbaran.umltojavagenerator.uml.exception.CodeGenerationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JavaTypeMapperTest {

    private final JavaTypeMapper mapper = new JavaTypeMapper();

    @ParameterizedTest
    @CsvSource({
            "Integer, int",
            "Real, double",
            "Boolean, boolean",
            "String, String"
    })
    void mapsSupportedUmlTypes(String umlType, String expectedJavaType) {
        assertEquals(expectedJavaType, mapper.map(umlType));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n", " \t\n "})
    void rejectsMissingUmlTypes(String umlType) {
        CodeGenerationException exception = assertThrows(
                CodeGenerationException.class,
                () -> mapper.map(umlType)
        );

        assertEquals("Missing UML type", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Date", "Vehicle", "int", "integer", "STRING", " Integer "})
    void rejectsUnsupportedUmlTypes(String umlType) {
        CodeGenerationException exception = assertThrows(
                CodeGenerationException.class,
                () -> mapper.map(umlType)
        );

        assertEquals("Unsupported UML type: " + umlType, exception.getMessage());
    }
}
