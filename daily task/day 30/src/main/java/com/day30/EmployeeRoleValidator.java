package com.day30;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class EmployeeRoleValidator
        implements ConstraintValidator<ValidEmployeeRole, String> {

    private static final Set<String> VALID_ROLES =
            Set.of("EMPLOYEE", "MANAGER", "ADMIN");

    @Override
    public boolean isValid(
            String role,
            ConstraintValidatorContext context) {

        return role != null && VALID_ROLES.contains(role);
    }
}