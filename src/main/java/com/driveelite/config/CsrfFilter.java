package com.driveelite.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * CSRF protection filter.
 * Generates a unique token per session and validates it on every POST request.
 * Supports both standard form submissions and multipart/form-data.
 * 
 * Usage in JSP forms:
 *   <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
 *
 * For multipart forms, also add the token to the form action URL as a fallback:
 *   <form action="...?csrfToken=${sessionScope.csrfToken}" method="post" enctype="multipart/form-data">
 */
@WebFilter(filterName = "CsrfFilter", urlPatterns = "/*")
public class CsrfFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(CsrfFilter.class);
    private static final String CSRF_TOKEN_ATTR = "csrfToken";
    private static final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("[DriveElite] CsrfFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req  = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(true);

        // Generate a CSRF token if one does not exist for this session
        if (session.getAttribute(CSRF_TOKEN_ATTR) == null) {
            String token = generateToken();
            session.setAttribute(CSRF_TOKEN_ATTR, token);
        }

        // Validate CSRF token on POST requests
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String sessionToken = (String) session.getAttribute(CSRF_TOKEN_ATTR);
            
            // Try reading from parameter (works for standard forms)
            String requestToken = req.getParameter(CSRF_TOKEN_ATTR);
            
            // Fallback: parse from query string (for multipart/form-data requests)
            if (requestToken == null) {
                requestToken = extractTokenFromQueryString(req.getQueryString());
            }

            if (sessionToken == null || !sessionToken.equals(requestToken)) {
                logger.warn("CSRF token mismatch on POST {} — expected: {}, got: {}",
                    req.getServletPath(), sessionToken, requestToken);
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token. Please refresh and try again.");
                return;
            }

            // Token validation successful. We no longer regenerate the token here 
            // to allow multi-tab usage and avoid back-button issues.

        }

        chain.doFilter(request, response);
    }

    /**
     * Extracts csrfToken from a raw query string.
     * Used as fallback for multipart requests where getParameter() may not work.
     */
    private String extractTokenFromQueryString(String queryString) {
        if (queryString == null || queryString.isEmpty()) {
            return null;
        }
        for (String param : queryString.split("&")) {
            String[] pair = param.split("=", 2);
            if (pair.length == 2 && CSRF_TOKEN_ATTR.equals(pair[0])) {
                return pair[1];
            }
        }
        return null;
    }

    private String generateToken() {
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    @Override
    public void destroy() {
        logger.info("[DriveElite] CsrfFilter destroyed.");
    }
}
