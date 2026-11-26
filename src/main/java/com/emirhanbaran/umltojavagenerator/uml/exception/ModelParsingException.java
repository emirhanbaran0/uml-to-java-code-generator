package com.emirhanbaran.umltojavagenerator.uml.exception;

public class ModelParsingException
        extends RuntimeException {

    public ModelParsingException(
            String message,
            Throwable cause) {
        super(message, cause);
    }
}