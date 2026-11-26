package com.emirhanbaran.umltojavagenerator.uml.model;

import java.util.List;

public record UmlModel(
        String name,
        List<UmlClass> classes
) {
    public UmlModel {
        classes = List.copyOf(classes);
    }
}
