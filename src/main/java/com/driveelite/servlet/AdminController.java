package com.driveelite.servlet;

import com.driveelite.dao.UserDAO;
import com.driveelite.models.User;
import org.mindrot.jbcrypt.BCrypt;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Admin panel for managing employers.
 * Only accessible to users with ADMIN role.
 *
 * GET  /admin                        → list all employers
 * GET  /admin?action=delete&id=X     → delete employer X
 * GET  /admin?action=edit&id=X       → show edit form for employer X
 * POST /admin                        → add new employer (or update if id present)
 */
@WebServlet("/admin")
public class AdminController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Auth is handled by AuthFilter — user is guaranteed to be ADMIN here

        String action = req.getParameter("action");

        // Handle delete action
        if ("delete".equals(action)) {
            try {
                int userId = Integer.parseInt(req.getParameter("id"));
                userDAO.delete(userId);
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Invalid user ID.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin");
            return;
        }

        // Handle delete client action
        if ("deleteClient".equals(action)) {
            try {
                int clientId = Integer.parseInt(req.getParameter("id"));
                userDAO.delete(clientId);
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Invalid client ID.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin");
            return;
        }

        // Handle edit action — load employer data for the form
        if ("edit".equals(action)) {
            try {
                int userId = Integer.parseInt(req.getParameter("id"));
                User employer = userDAO.findById(userId);
                req.setAttribute("editEmployer", employer);
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Invalid user ID.");
            }
        }

        // List all employers
        List<User> employers = userDAO.findAllByRole("EMPLOYER");
        req.setAttribute("employers", employers);
        
        // List all clients
        List<User> clients = userDAO.findAllByRole("CLIENT");
        req.setAttribute("clients", clients);

        req.getRequestDispatcher("/admin.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Auth is handled by AuthFilter — user is guaranteed to be ADMIN here

        String idParam = req.getParameter("id");
        String firstName = req.getParameter("first_name");
        String lastName  = req.getParameter("last_name");
        String email     = req.getParameter("email");
        String password  = req.getParameter("password");

        if (idParam != null && !idParam.isEmpty()) {
            // --- Update existing employer ---
            try {
                int userId = Integer.parseInt(idParam);
                User employer = userDAO.findById(userId);
                if (employer != null) {
                    employer.setFirstName(firstName);
                    employer.setLastName(lastName);
                    employer.setEmail(email);
                    if (password != null && !password.isEmpty()) {
                        employer.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
                    }
                    employer.setRole("EMPLOYER");
                    userDAO.update(employer);
                }
            } catch (NumberFormatException e) {
                // Invalid ID — ignore silently, redirect below
            }
        } else {
            // --- Add new employer ---
            User employer = new User();
            employer.setFirstName(firstName);
            employer.setLastName(lastName);
            employer.setEmail(email);
            employer.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
            employer.setRole("EMPLOYER");
            userDAO.save(employer);
        }

        resp.sendRedirect(req.getContextPath() + "/admin");
    }

}
