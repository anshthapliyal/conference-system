package com.ansh.ConferenceManagementSystem.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    private final Logger logger = LoggerFactory.getLogger(PerformanceAspect.class);

    @Around("execution(* com.ansh.ConferenceManagementSystem.service.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        logger.info("Executing Admin Method: {}", joinPoint.getSignature());

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            logger.error("Error in Admin Method: {}", joinPoint.getSignature(), e);
            throw e;
        }

        long endTime = System.currentTimeMillis();
        logger.info("Execution Time for {} : {} ms", joinPoint.getSignature(), (endTime - startTime));

        return result;
    }
}