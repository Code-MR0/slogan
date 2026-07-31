package com.ccb.slogan.config;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * SPA (Single Page Application) Filter for Vue Router History mode.
 * Forwards all non-API, non-static GET requests to /index.html
 * so that Vue Router can handle client-side routing.
 */
@Component
@Order(1)
public class SpaWebFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getRequestURI();

        // Let API calls, static files, and the index page pass through
        if (path.startsWith("/api/")
                || path.startsWith("/static/")
                || path.startsWith("/webjars/")
                || path.startsWith("/swagger")
                || path.startsWith("/v2/")
                || path.startsWith("/doc.html")
                || path.startsWith("/favicon.ico")
                || path.contains(".")) {
            chain.doFilter(request, response);
            return;
        }

        // Forward to index.html for Vue Router to handle
        request.getRequestDispatcher("/index.html").forward(request, response);
    }
}
