package com.emirhanbaran.umltojavagenerator.uml.validation;

import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;
import java.util.List;

public interface ValidationRule {

    List<ValidationIssue> validate(UmlModel model);
}
