package com.ansh.ConferenceManagementSystem.aspect;

import com.ansh.ConferenceManagementSystem.dto.AdminDTO;
import com.ansh.ConferenceManagementSystem.dto.CandidateDTO;
import com.ansh.ConferenceManagementSystem.exception.ValidationException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ValidationAspect {

    private final Logger logger = LoggerFactory.getLogger(ValidationAspect.class);

    @Before("execution(* com.ansh.ConferenceManagementSystem.service.SuperAdminServiceImpl.addAdmin(..)) && args(adminDTO)")
    public void validateAdmin(JoinPoint joinPoint, AdminDTO adminDTO) {
        logger.info("Validating Admin DTO before method execution: {}", joinPoint.getSignature());

        if (adminDTO.getUsername() == null || adminDTO.getUsername().trim().isEmpty()) {
            throw new ValidationException("Admin username cannot be empty");
        }
        if (adminDTO.getPassword() == null || adminDTO.getPassword().length() < 6) {
            throw new ValidationException("Admin password must be at least 6 characters long");
        }
        logger.info("Validation passed for Admin DTO: {}", adminDTO.getUsername());
    }

    @Before("execution(* com.ansh.ConferenceManagementSystem.service.AdminServiceImpl.addCandidate(..)) && args(candidateDTO)")
    public void validateCandidate(JoinPoint joinPoint, CandidateDTO candidateDTO) {
        logger.info("Validating Candidate DTO before method execution: {}", joinPoint.getSignature());

        if (candidateDTO.getUsername() == null || candidateDTO.getUsername().trim().isEmpty()) {
            throw new ValidationException("Username cannot be empty");
        }
        if (candidateDTO.getPassword() == null || candidateDTO.getPassword().length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long");
        }

        logger.info("Validation passed for Candidate DTO: {}", candidateDTO.getUsername());
    }
}