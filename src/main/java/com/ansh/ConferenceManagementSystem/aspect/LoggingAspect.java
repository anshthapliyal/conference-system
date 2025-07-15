package com.ansh.ConferenceManagementSystem.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class LoggingAspect {

    @Pointcut("execution(* com.ansh.ConferenceManagementSystem.rest.*.*(..))")
    private void getCandidatesAspect(){}

    Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    @Before("getCandidatesAspect()")
    public void beforeGetCandidates() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("====> User Logging -> "+authentication.getName());
        System.out.println("----> User Authorities -> "+authentication.getAuthorities());
        logger.info("User Logged-in: " + authentication.getName());
    }
}
