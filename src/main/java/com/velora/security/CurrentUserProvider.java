package com.velora.security;

import com.velora.entity.Role;
import com.velora.entity.User;
import com.velora.exception.ForbiddenActionException;
import com.velora.exception.ResourceNotFoundException;
import com.velora.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Resolves the authenticated principal to the database user required by services.
 */
@Component
public class CurrentUserProvider {

    private final UserRepository userRepository;

    public CurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal() instanceof String) {
            throw new ForbiddenActionException("Authentication is required for this action");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", authentication.getName()));
    }

    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    public User requireAdmin() {
        User user = requireUser();
        if (user.getRole() != Role.ADMIN && !isAdmin()) {
            throw new ForbiddenActionException("Administrator role is required for this action");
        }
        return user;
    }
}
