package com.emirhanbaran.umltojavagenerator.uml.parser;


import com.emirhanbaran.umltojavagenerator.uml.model.UmlModel;

import java.io.InputStream;

public class Main {

    public static void main(String[] args) throws Exception {

        UmlModelParser parser = new UmlModelParser();

        try (InputStream input = Main.class
                .getResourceAsStream("/vehicle-model.xml")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Model file not found"
                );
            }

            UmlModel model = parser.parse(input);

            System.out.println("Model: " + model.name());

            model.classes().forEach(umlClass -> {

                System.out.println(
                        "\nClass: " + umlClass.name()
                );

                System.out.println(
                        "Extends: " + umlClass.superClass()
                );

                umlClass.attributes().forEach(
                        System.out::println
                );
            });
        }
    }
}
