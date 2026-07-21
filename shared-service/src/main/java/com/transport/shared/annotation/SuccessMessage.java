package com.transport.shared.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to specify a success message for a controller method.
 * The message will be constructed by the ResponseWrapperAdvice.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SuccessMessage {
    /**
     * The entity being acted upon (e.g., "Group", "Expense").
     */
    String entity();
 
    /**
     * The action performed (e.g., "created", "updated", "deleted", "fetched").
     * This will be used with a template in MessageConstant.
     */
    String action() default "created";
}