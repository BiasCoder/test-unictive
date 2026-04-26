package com.testunictive.util;

import com.testunictive.enums.Role;
import com.testunictive.exception.BadRequestException;
import com.testunictive.security.service.AuthenticatedUser;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AuthenticatedUser requireAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken
                || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new BadRequestException("Authenticated user is required");
        }
        return user;
    }

    public static boolean isAdmin() {
        return requireAuthenticatedUser().getRole() == Role.ADMIN;
    }

    public static boolean canAccessUser(Long targetUserId) {
        AuthenticatedUser currentUser = requireAuthenticatedUser();
        return currentUser.getRole() == Role.ADMIN || currentUser.getId().equals(targetUserId);
    }
}
