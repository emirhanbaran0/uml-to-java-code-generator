package com.emirhanbaran.umltojavagenerator.uml.parser;

import com.emirhanbaran.umltojavagenerator.uml.exception.ModelParsingException;
import com.emirhanbaran.umltojavagenerator.uml.model.*;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class UmlModelParser {

    public UmlModel parse(InputStream inputStream) {

        try {
            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl",
                    true
            );

            factory.setAttribute(
                    javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD, ""
            );

            factory.setAttribute(
                    javax.xml.XMLConstants.ACCESS_EXTERNAL_SCHEMA, ""
            );

            Document document = factory
                    .newDocumentBuilder()
                    .parse(inputStream);

            Element root = document.getDocumentElement();

            if (!"model".equals(root.getTagName())) {
                throw new IllegalArgumentException(
                        "Expected model root element"
                );
            }

            List<UmlClass> classes = new ArrayList<>();

            for (Element element : children(root, "class")) {
                classes.add(parseClass(element));
            }

            return new UmlModel(
                    root.getAttribute("name"),
                    classes
            );

        } catch (Exception exception) {
            throw new ModelParsingException(
                    "Failed to parse UML model",
                    exception
            );
        }
    }

    private UmlClass parseClass(Element element) {

        List<UmlAttribute> attributes = new ArrayList<>();

        for (Element attribute :
                children(element, "attribute")) {

            String visibility =
                    attribute.getAttribute("visibility");

            attributes.add(new UmlAttribute(
                    attribute.getAttribute("name"),
                    attribute.getAttribute("type"),
                    visibility.isBlank() ? "private" : visibility
            ));
        }

        return new UmlClass(
                element.getAttribute("name"),
                element.getAttribute("extends"),
                attributes
        );
    }

    private List<Element> children(
            Element parent, String tagName) {

        List<Element> result = new ArrayList<>();

        NodeList nodes = parent.getChildNodes();

        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element element
                    && tagName.equals(element.getTagName())) {
                result.add(element);
            }
        }

        return result;
    }
}
