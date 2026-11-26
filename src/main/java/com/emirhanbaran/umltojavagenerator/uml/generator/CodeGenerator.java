package com.emirhanbaran.umltojavagenerator.uml.generator;

import com.emirhanbaran.umltojavagenerator.uml.model.UmlClass;

public interface CodeGenerator {

    String generate(UmlClass umlClass);
}
