package com.transport.shared.exception;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String resourceName, Long id) {
        super(
                String.format("%s not found with id: %d", resourceName, id),
                "RESOURCE_NOT_FOUND",
                404
        );
    }

    public ResourceNotFoundException(String resourceName, String field, String value) {
        super(
                String.format("%s not found with %s: %s", resourceName, field, value),
                "RESOURCE_NOT_FOUND",
                404
        );
    }
}
