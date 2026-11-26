package com.emirhanbaran.umltojavagenerator.uml.model;

import java.util.List;

public record UmlClass(
        String name,
        String superClass,
        List<UmlAttribute> attributes
) {
    public UmlClass {
        attributes = List.copyOf(attributes);
    }
}
