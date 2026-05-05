package com.driveelite.servlet;

import com.driveelite.dao.UserDAO;
import com.driveelite.models.User;
import org.mindrot.jbcrypt.BCrypt;
import com.driveelite.util.EmailUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Random;

/**
 * Handles the "Forgot Password" and "Reset Password" flow.
 *
 * GET  /forgot-password → Shows the email input form
 * POST /forgot-password → Verifies email, stores in session, redirects to reset
 * GET  /reset-password  → Shows the new password form (requires session email)
 * POST /reset-password  → Updates the password in the database
 */
@WebServlet(urlPatterns = {"/forgot-password", "/reset-password"})
public class ForgotPasswordController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/forgot-password".equals(path)) {
            req.getRequestDispatcher("/forgot-password.jsp").forward(req, resp);
        } else if ("/reset-password".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("reset_email") == null) {
                resp.sendRedirect(req.getContextPath() + "/forgot-password");
                return;
            }
            req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/forgot-password".equals(path)) {
            String email = req.getParameter("email");
            User user = userDAO.findByEmail(email);

            if (user != null) {
                // Generate a 6-digit OTP
                String otp = String.format("%06d", new Random().nextInt(999999));
                
                // Store in session
                HttpSession session = req.getSession();
                session.setAttribute("reset_email", email);
                session.setAttribute("reset_otp", otp);

                // Send email
                try {
                    String subject = "DriveElite - Réinitialisation de votre mot de passe";
                    String message = "Bonjour " + user.getFirstName() + ",\n\n"
                                   + "Vous avez demandé la réinitialisation de votre mot de passe.\n"
                                   + "Voici votre code de vérification à 6 chiffres : " + otp + "\n\n"
                                   + "Si vous n'êtes pas à l'origine de cette demande, veuillez ignorer cet e-mail.\n\n"
                                   + "Cordialement,\nL'équipe DriveElite";
                    EmailUtil.sendEmail(email, subject, message);
                } catch (Exception e) {
                    System.out.println("DEV MODE: E-mail failed to send (SMTP not configured). Auto-filling OTP in UI.");
                    session.setAttribute("devModeAutoFill", true);
                }

                resp.sendRedirect(req.getContextPath() + "/reset-password");
            } else {
                req.setAttribute("error", "Aucun compte associé à cette adresse e-mail.");
                req.getRequestDispatcher("/forgot-password.jsp").forward(req, resp);
            }

        } else if ("/reset-password".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session == null || session.getAttribute("reset_email") == null) {
                resp.sendRedirect(req.getContextPath() + "/forgot-password");
                return;
            }

            String email = (String) session.getAttribute("reset_email");
            String expectedOtp = (String) session.getAttribute("reset_otp");
            String inputOtp = req.getParameter("otp");
            String newPassword = req.getParameter("new_password");
            String confirmPassword = req.getParameter("confirm_password");

            if (expectedOtp == null || !expectedOtp.equals(inputOtp)) {
                req.setAttribute("error", "Code de vérification invalide.");
                req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
                return;
            }

            if (newPassword == null || !newPassword.equals(confirmPassword)) {
                req.setAttribute("error", "Les mots de passe ne correspondent pas.");
                req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
                return;
            }

            // Hash new password and update
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            boolean success = userDAO.updatePassword(email, hashedPassword);

            if (success) {
                session.removeAttribute("reset_email");
                session.removeAttribute("reset_otp");
                session.removeAttribute("devModeAutoFill");
                req.setAttribute("success", "Votre mot de passe a été réinitialisé avec succès.");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
            } else {
                req.setAttribute("error", "Erreur lors de la réinitialisation du mot de passe.");
                req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
            }
        }
    }
}
