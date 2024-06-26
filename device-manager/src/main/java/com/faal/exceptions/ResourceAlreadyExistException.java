package com.faal.exceptions;


public class ResourceAlreadyExistException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ResourceAlreadyExistException(String entity, Object value) {
        super(entity + " in conflict with the value : " + value);
    }

    public ResourceAlreadyExistException(String entity, String fieldName, String value) {
        super(entity + " already exists  : "  + fieldName + " : " + fieldName);
    }




}
