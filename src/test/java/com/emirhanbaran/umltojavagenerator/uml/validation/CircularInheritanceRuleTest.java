package com.emirhanbaran.umltojavagenerator.uml.validation;

import com.emirhanbaran.umltojavagenerator.uml.exception.CodeGenerationException;
import com.emirhanbaran.umltojavagenerator.uml.generator.CodeGenerator;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlClass;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;
import com.emirhanbaran.umltojavagenerator.uml.service.GenerationService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CircularInheritanceRuleTest {
    private final CircularInheritanceRule rule = new CircularInheritanceRule();

    @Test
    void detectsSelfInheritance() {
        assertEquals(List.of(new ValidationIssue("VAL-002", "A",
                "Circular inheritance: A -> A")), rule.validate(model(type("A", "A"))));
    }

    @Test
    void detectsTwoClassCycle() {
        assertEquals(List.of(new ValidationIssue("VAL-002", "A",
                "Circular inheritance: A -> B -> A")),
                rule.validate(model(type("A", "B"), type("B", "A"))));
    }

    @Test
    void reportsCycleOnceAndExcludesClassesLeadingIntoIt() {
        assertEquals(List.of(new ValidationIssue("VAL-002", "A",
                "Circular inheritance: A -> B -> C -> A")), rule.validate(model(
                type("Child", "A"), type("A", "B"), type("B", "C"),
                type("C", "A"), type("OtherChild", "B"))));
    }

    @Test
    void detectsDisconnectedCycles() {
        assertEquals(2, rule.validate(model(type("A", "B"), type("B", "A"),
                type("C", "D"), type("D", "C"))).size());
    }

    @Test
    void acceptsEmptyModelAndAcyclicHierarchies() {
        assertTrue(rule.validate(model()).isEmpty());
        assertTrue(rule.validate(model(type("A", null), type("B", "A"),
                type("C", "A"), type("D", ""), type("E", "External"))).isEmpty());
    }

    @Test
    void handlesDeepChainsWithoutRecursion() {
        List<UmlClass> classes = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            classes.add(type("Class" + i, "Class" + (i + 1)));
        }
        assertTrue(rule.validate(new UmlModel("Deep", classes)).isEmpty());
    }

    @Test
    void preventsGenerationWhenInheritanceIsCircular() {
        CodeGenerator generator = mock(CodeGenerator.class);
        GenerationService service = new GenerationService(
                new ValidationEngine(List.of(rule)), generator);

        CodeGenerationException exception = assertThrows(CodeGenerationException.class,
                () -> service.generate(model(type("A", "B"), type("B", "A"))));

        assertTrue(exception.getMessage().contains("Circular inheritance: A -> B -> A"));
        verifyNoInteractions(generator);
    }

    private static UmlClass type(String name, String parent) {
        return new UmlClass(name, parent, List.of());
    }

    private static UmlModel model(UmlClass... classes) {
        return new UmlModel("Test", List.of(classes));
    }
}
