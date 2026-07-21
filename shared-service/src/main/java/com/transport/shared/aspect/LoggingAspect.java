package com.transport.shared.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    @Around("@annotation(com.transport.shared.annotation.LogExecutionTime)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        Object result = joinPoint.proceed();

        long executionTime = System.currentTimeMillis() - start;
        log.info("Method {}.{} executed in {} ms", className, methodName, executionTime);

        return result;
    }

    @Around("execution(* com.transport.*.controller.*.*(..))")
    public Object logApiRequests(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        log.info("API Request: {}.{} with arguments: {}", className, methodName,
                joinPoint.getArgs());

        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long executionTime = System.currentTimeMillis() - start;

        log.info("API Response: {}.{} executed in {} ms", className, methodName, executionTime);

        return result;
    }
}
