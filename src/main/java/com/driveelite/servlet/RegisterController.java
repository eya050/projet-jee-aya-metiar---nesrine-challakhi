package com.driveelite.servlet;

import com.driveelite.dao.UserDAO;
import com.driveelite.models.User;
import org.mindrot.jbcrypt.BCrypt;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Handles user registration.
 * GET  /register  → displays registration form
 * POST /register  → creates new user and auto-logs in
 */
@WebServlet("/register")
public class RegisterController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String firstName = req.getParameter("first_name");
        String lastName  = req.getParameter("last_name");
        String email     = req.getParameter("email");
        String password  = req.getParameter("password");

        // --- Input Validation ---
        StringBuilder errors = new StringBuilder();

        if (firstName == null || firstName.trim().isEmpty()) {
            errors.append("First name is required. ");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            errors.append("Last name is required. ");
        }
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            errors.append("Valid email address is required. ");
        }
        if (password == null || password.length() < 6) {
            errors.append("Password must be at least 6 characters. ");
        }

        if (errors.length() > 0) {
            req.setAttribute("error", errors.toString().trim());
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        // Check if email already exists
        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.findByEmail(normalizedEmail) != null) {
            req.setAttribute("error", "This email is already registered.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        // Create new user with CLIENT role
        User user = new User();
        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setRole("CLIENT");

        if (userDAO.save(user)) {
            // Auto-login after successful registration
            User savedUser = userDAO.findByEmail(email);
            HttpSession session = req.getSession();
            session.setAttribute("user", savedUser);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } else {
            req.setAttribute("error", "Registration failed. Please try again.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        }
    }
}
