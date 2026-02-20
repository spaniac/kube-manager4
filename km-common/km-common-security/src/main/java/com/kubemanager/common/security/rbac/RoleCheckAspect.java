package com.kubemanager.common.security.rbac;

import com.kubemanager.common.core.exception.CommonErrorCode;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.security.context.SecurityContextHolder;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Set;

@Aspect
@Component
public class RoleCheckAspect {

    @Before("@annotation(requireRole)")
    public void checkRole(RequireRole requireRole) {
        var principal = SecurityContextHolder.current();
        if (principal == null) {
            throw new KmException(CommonErrorCode.UNAUTHORIZED);
        }

        Set<PlatformRole> required = Set.of(requireRole.value());
        boolean hasRole = principal.roles().stream()
                .map(role -> role.toUpperCase().replace("-", "_"))
                .map(PlatformRole::valueOf)
                .anyMatch(required::contains);

        if (!hasRole) {
            throw new KmException(CommonErrorCode.FORBIDDEN);
        }
    }
}
