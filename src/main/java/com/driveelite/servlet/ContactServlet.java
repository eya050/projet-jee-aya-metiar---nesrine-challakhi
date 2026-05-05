package com.driveelite.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet handling the Contact page.
 * Demonstrates basic GET and POST methods.
 */
@WebServlet("/contact")
public class ContactServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Handles the GET request to display the contact form.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Forward the request to the contact.jsp page
        req.getRequestDispatcher("/contact.jsp").forward(req, resp);
    }

    /**
     * Handles the POST request when the user submits the contact form.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Retrieve form data
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String message = req.getParameter("message");

        // Basic validation
        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty() || message == null || message.trim().isEmpty()) {
            req.setAttribute("errorMessage", "Veuillez remplir tous les champs du formulaire.");
            req.getRequestDispatcher("/contact.jsp").forward(req, resp);
            return;
        }

        // In a real application, you would save this to the database or send an email here.
        // For this project, we simply show a success message to the user.
        
        System.out.println("Nouveau message reçu de : " + name + " (" + email + ")");
        System.out.println("Message : " + message);

        req.setAttribute("successMessage", "Merci " + name + " ! Votre message a été envoyé avec succès. Nous vous répondrons bientôt.");
        
        // Forward back to the form with the success message
        req.getRequestDispatcher("/contact.jsp").forward(req, resp);
    }
}
