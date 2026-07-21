package com.transport.shared.config;

import com.transport.shared.exception.ResourceNotFoundException;
import feign.codec.ErrorDecoder;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
public class CustomErrorDecoder implements ErrorDecoder {
    private final ErrorDecoder defaultDecoder = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, feign.Response response) {
        if (response.status() == 404) {
            return new ResourceNotFoundException("Resource not found", "id", "unknown");
        }
        return defaultDecoder.decode(methodKey, response);
    }
}
