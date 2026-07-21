package com.transport.shared.api;


import com.transport.shared.annotation.SuccessMessage;
import com.transport.shared.constant.MessageConstant;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * @author Bikalpa Chaudharii
 * @created 26/2/23
 */
@RestControllerAdvice
public class ResponseWrapperAdvice implements ResponseBodyAdvice<Object> {
    @Override
    public boolean supports(@NonNull MethodParameter returnType, @NonNull Class converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            @NonNull MethodParameter returnType,
            @NonNull MediaType contentType,
            @NonNull Class converterType,
            @NonNull ServerHttpRequest request,
            @NonNull ServerHttpResponse response) {

        // prevent double wrapping
        if (body instanceof ApiResponse) {
            return body;
        }

        String message = null;
        SuccessMessage successMessage = returnType.getMethodAnnotation(SuccessMessage.class);
        if (successMessage != null) {
            message = String.format(MessageConstant.SUCCESS_TEMPLATE, successMessage.entity(), successMessage.action());
        }

        return ApiResponse.success(body, request.getURI().getPath(), message);
    }
}
