package com.namesa.config;

import com.namesa.domain.access.user.User;
import com.namesa.services.SessionTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class CookieAuthenticationFilter extends OncePerRequestFilter {
    private final SessionTokenService tokens;

    public CookieAuthenticationFilter(SessionTokenService tokens) {
        this.tokens = tokens;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            Arrays.stream(cookies)
                .filter(cookie -> SessionTokenService.COOKIE_NAME.equals(cookie.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .flatMap(tokens::authenticate)
                .ifPresent(this::setAuthentication);
        }
        chain.doFilter(request, response);
    }

    private void setAuthentication(User user) {
        var authority = new SimpleGrantedAuthority("ROLE_" + user.getAccessProfile().name());
        var authentication = new UsernamePasswordAuthenticationToken(user.getId(), null, java.util.List.of(authority));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
