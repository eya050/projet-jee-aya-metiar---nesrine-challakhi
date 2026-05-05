package com.driveelite.servlet;

import com.driveelite.dao.InvoiceDAO;
import com.driveelite.models.Invoice;
import com.driveelite.models.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Handles invoice display.
 * Data is fetched from the database (NOT recalculated).
 *
 * GET /invoice?bookingId=X  → show invoice for booking X
 * GET /invoice?id=X         → show invoice by invoice ID
 */
@WebServlet("/invoice")
public class InvoiceController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Require authentication
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Lookup invoice by bookingId or by invoice id
        String bookingIdStr = req.getParameter("bookingId");
        String invoiceIdStr = req.getParameter("id");

        Invoice invoice = null;
        try {
            if (bookingIdStr != null && !bookingIdStr.isEmpty()) {
                invoice = invoiceDAO.findByBookingId(Integer.parseInt(bookingIdStr));
            } else if (invoiceIdStr != null && !invoiceIdStr.isEmpty()) {
                invoice = invoiceDAO.findById(Integer.parseInt(invoiceIdStr));
            }
        } catch (NumberFormatException e) {
            // Invalid ID parameter — invoice stays null, page will show "not found"
        }

        req.setAttribute("invoice", invoice);
        req.getRequestDispatcher("/invoice.jsp").forward(req, resp);
    }
}
