package com.emirhanbaran.umltojavagenerator.uml.service;

import com.emirhanbaran.umltojavagenerator.uml.exception.CodeGenerationException;
import com.emirhanbaran.umltojavagenerator.uml.generator.CodeGenerator;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlClass;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;
import com.emirhanbaran.umltojavagenerator.uml.validation.ValidationEngine;
import com.emirhanbaran.umltojavagenerator.uml.validation.ValidationIssue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenerationServiceTest {

    @Mock
    private ValidationEngine validator;

    @Mock
    private CodeGenerator generator;

    @InjectMocks
    private GenerationService service;

    @Test
    void generatesOneFilePerClassInModelOrder() {
        UmlClass vehicle = new UmlClass("Vehicle", "", List.of());
        UmlClass car = new UmlClass("Car", "Vehicle", List.of());
        UmlModel model = new UmlModel("Vehicles", List.of(vehicle, car));
        when(validator.validate(model)).thenReturn(List.of());
        when(generator.generate(vehicle)).thenReturn("source for Vehicle");
        when(generator.generate(car)).thenReturn("source for Car");

        Map<String, String> files = service.generate(model);

        assertEquals(Map.of(
                "Vehicle.java", "source for Vehicle",
                "Car.java", "source for Car"), files);
        assertEquals(List.of("Vehicle.java", "Car.java"), new ArrayList<>(files.keySet()));
        InOrder order = inOrder(validator, generator);
        order.verify(validator).validate(model);
        order.verify(generator).generate(vehicle);
        order.verify(generator).generate(car);
        verifyNoMoreInteractions(validator, generator);
    }

    @Test
    void returnsNoFilesForEmptyModel() {
        UmlModel model = new UmlModel("Empty", List.of());
        when(validator.validate(model)).thenReturn(List.of());

        assertTrue(service.generate(model).isEmpty());

        verify(validator).validate(model);
        verifyNoInteractions(generator);
    }

    @Test
    void rejectsInvalidModelBeforeGeneratingAnyFiles() {
        UmlModel model = new UmlModel("Vehicles", List.of(
                new UmlClass("Vehicle", "", List.of())));
        ValidationIssue issue = new ValidationIssue(
                "VAL-001", "Vehicle.speed", "Attribute must have a type");
        when(validator.validate(model)).thenReturn(List.of(issue));

        CodeGenerationException exception = assertThrows(
                CodeGenerationException.class, () -> service.generate(model));

        assertEquals("Model validation failed: " + List.of(issue), exception.getMessage());
        verify(validator).validate(model);
        verifyNoInteractions(generator);
    }

    @Test
    void rejectsDuplicateClassNamesBeforeGeneratingDuplicate() {
        UmlClass first = new UmlClass("Vehicle", "", List.of());
        UmlClass duplicate = new UmlClass("Vehicle", "Other", List.of());
        UmlModel model = new UmlModel("Vehicles", List.of(first, duplicate));
        when(validator.validate(model)).thenReturn(List.of());
        when(generator.generate(first)).thenReturn("source");

        CodeGenerationException exception = assertThrows(CodeGenerationException.class,
                () -> service.generate(model));

        assertEquals("Duplicate class: Vehicle", exception.getMessage());
        verify(generator).generate(first);
        verify(generator, never()).generate(duplicate);
        verifyNoMoreInteractions(generator);
    }

    @Test
    void propagatesGeneratorFailure() {
        UmlClass vehicle = new UmlClass("Vehicle", "", List.of());
        UmlModel model = new UmlModel("Vehicles", List.of(vehicle));
        CodeGenerationException failure = new CodeGenerationException("Unsupported UML type: Date");
        when(validator.validate(model)).thenReturn(List.of());
        when(generator.generate(vehicle)).thenThrow(failure);

        assertSame(failure, assertThrows(CodeGenerationException.class,
                () -> service.generate(model)));

        verify(validator).validate(model);
        verify(generator).generate(vehicle);
    }
}
