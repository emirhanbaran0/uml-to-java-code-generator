package com.emirhanbaran.umltojavagenerator.uml.generator;

import com.emirhanbaran.umltojavagenerator.uml.exception.CodeGenerationException;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlAttribute;
import com.emirhanbaran.umltojavagenerator.uml.model.UmlClass;

import javax.lang.model.SourceVersion;
import java.util.Set;

public class JavaCodeGenerator
        implements CodeGenerator {

    private final JavaTypeMapper typeMapper;

    private static final Set<String> VISIBILITIES =
            Set.of("public", "private", "protected", "package");

    public JavaCodeGenerator(JavaTypeMapper typeMapper) {
        this.typeMapper = typeMapper;
    }

    @Override
    public String generate(UmlClass umlClass) {

        validateIdentifier(umlClass.name());

        StringBuilder code = new StringBuilder();

        code.append("public class ")
                .append(umlClass.name());

        if (umlClass.superClass() != null
                && !umlClass.superClass().isBlank()) {

            validateIdentifier(umlClass.superClass());

            code.append(" extends ")
                    .append(umlClass.superClass());
        }

        code.append(" {\n");

        for (UmlAttribute attribute : umlClass.attributes()) {

            validateIdentifier(attribute.name());

            String visibility = attribute.visibility();

            if (visibility == null
                    || !VISIBILITIES.contains(visibility)) {
                throw new CodeGenerationException(
                        "Invalid visibility: " + visibility
                );
            }

            code.append("    ");

            if (!visibility.equals("package")) {
                code.append(visibility).append(" ");
            }

            code.append(typeMapper.map(attribute.type()))
                    .append(" ")
                    .append(attribute.name())
                    .append(";\n");
        }

        code.append("}\n");

        return code.toString();
    }

    private void validateIdentifier(String name) {

        if (name == null
                || !SourceVersion.isIdentifier(name)
                || SourceVersion.isKeyword(name)) {

            throw new CodeGenerationException(
                    "Invalid Java identifier: " + name
            );
        }
    }
}