package com.sporty.settlement.api;

import com.sporty.settlement.application.OutcomeRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UrlPathHelper;

@Component
public class OutcomeRateLimitFilter extends OncePerRequestFilter {

    private static final UrlPathHelper PATHS = new UrlPathHelper();

    private final OutcomeRateLimiter limiter;

    public OutcomeRateLimitFilter(OutcomeRateLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {
        if (!isPublish(request) || limiter.allow(request.getRemoteAddr())) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(429);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"too many requests\"}");
    }

    private static boolean isPublish(HttpServletRequest request) {
        if (!"POST".equals(request.getMethod())) {
            return false;
        }
        // Same decoding Spring MVC uses to route, so "/event%2Doutcomes" and "/event-outcomes;x=1" count too.
        return "/event-outcomes".equals(PATHS.getPathWithinApplication(request));
    }
}
