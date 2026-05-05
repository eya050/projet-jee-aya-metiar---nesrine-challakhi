package com.driveelite.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Handles user preferences: language and theme.
 * GET /preferences?lang=fr&theme=light&redirect=/cars
 * Stores preferences in the session.
 */
@WebServlet("/preferences")
public class PreferencesController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(true);

        String lang = req.getParameter("lang");
        if (lang != null && (lang.equals("en") || lang.equals("fr") || lang.equals("ar"))) {
            session.setAttribute("lang", lang);
        }

        String theme = req.getParameter("theme");
        if (theme != null && (theme.equals("dark") || theme.equals("light"))) {
            session.setAttribute("theme", theme);
        }

        // Redirect back to the referring page
        String redirect = req.getParameter("redirect");
        if (redirect == null || redirect.isEmpty()) {
            redirect = req.getHeader("Referer");
        }
        if (redirect == null || redirect.isEmpty()) {
            redirect = req.getContextPath() + "/";
        }
        resp.sendRedirect(redirect);
    }
}
