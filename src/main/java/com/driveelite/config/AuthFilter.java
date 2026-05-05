package com.driveelite.config;

import com.driveelite.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;


/**
 * Centralized authentication filter.
 * Protects secured URLs and redirects unauthenticated users to login.
 * Also enforces role-based access for /admin and /employer endpoints.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {
    "/dashboard", "/book", "/payment", "/invoice", "/admin", "/employer", "/preferences"
})
public class AuthFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuthFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("[DriveElite] AuthFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req  = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        // Check if user is authenticated
        if (user == null) {
            logger.warn("Unauthenticated access attempt to: {}", path);
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Role-based access control
        if ("/admin".equals(path) && !"ADMIN".equals(user.getRole())) {
            logger.warn("Unauthorized access attempt to /admin by user: {} (role: {})", user.getEmail(), user.getRole());
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if ("/employer".equals(path) && !"EMPLOYER".equals(user.getRole())) {
            logger.warn("Unauthorized access attempt to /employer by user: {} (role: {})", user.getEmail(), user.getRole());
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // User is authenticated and authorized — continue
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        logger.info("[DriveElite] AuthFilter destroyed.");
    }
}
