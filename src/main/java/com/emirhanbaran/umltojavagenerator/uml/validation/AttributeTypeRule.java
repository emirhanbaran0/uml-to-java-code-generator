package com.emirhanbaran.umltojavagenerator.uml.validation;


import com.emirhanbaran.umltojavagenerator.uml.model.UmlAttribute;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlClass;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;

import java.util.ArrayList;
import java.util.List;


public class AttributeTypeRule
        implements ValidationRule {

    @Override
    public List<ValidationIssue> validate(UmlModel model) {

        List<ValidationIssue> issues = new ArrayList<>();

        for (UmlClass umlClass : model.classes()) {

            for (UmlAttribute attribute :
                    umlClass.attributes()) {

                if (attribute.type() == null
                        || attribute.type().isBlank()) {

                    issues.add(new ValidationIssue(
                            "VAL-001",
                            umlClass.name() + "." + attribute.name(),
                            "Attribute must have a type"
                    ));
                }
            }
        }

        return issues;
    }
}
