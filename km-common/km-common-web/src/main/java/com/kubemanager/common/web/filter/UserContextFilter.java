package com.kubemanager.common.web.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.kubemanager.common.core.constant.Headers;
import com.kubemanager.common.security.context.SecurityContextHolder;
import com.kubemanager.common.web.context.UserContext;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class UserContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String userId = request.getHeader(Headers.X_USER_ID);
        String username = request.getHeader(Headers.X_USER_NAME);
        String rolesHeader = request.getHeader(Headers.X_USER_ROLES);

        List<String> roles = (rolesHeader != null && !rolesHeader.isBlank())
                ? Arrays.asList(rolesHeader.split(","))
                : Collections.emptyList();

        UserContext ctx = new UserContext(userId, username, roles);

        if (userId != null && !userId.isBlank()) {
            SecurityContextHolder.set(
                    new SecurityContextHolder.UserPrincipal(userId, username, roles));
        }

        final FilterChain chain = filterChain;
        final HttpServletRequest req = request;
        final HttpServletResponse res = response;

        try {
            UserContext.run(ctx, () -> {
                try {
                    chain.doFilter(req, res);
                } catch (IOException | ServletException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (RuntimeException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IOException ioEx) {
                throw ioEx;
            } else if (cause instanceof ServletException servletEx) {
                throw servletEx;
            }
            throw e;
        } finally {
            SecurityContextHolder.clear();
        }
    }
}
