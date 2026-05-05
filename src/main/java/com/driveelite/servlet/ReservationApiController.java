package com.driveelite.servlet;

import com.driveelite.dao.BookingDAO;
import com.driveelite.dao.InvoiceDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/reservations/*")
public class ReservationApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDAO bookingDAO = new BookingDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo(); // e.g. "/1/confirm"
        if (pathInfo == null || pathInfo.split("/").length < 3) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"success\": false, \"message\": \"Invalid endpoint\"}");
            return;
        }

        String[] parts = pathInfo.split("/");
        int bookingId;
        try {
            bookingId = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"success\": false, \"message\": \"Invalid booking ID\"}");
            return;
        }

        String action = parts[2];

        try {
            if ("confirm".equals(action)) {
                bookingDAO.updateStatus(bookingId, "CONFIRMED");
                resp.getWriter().write("{\"success\": true, \"newStatus\": \"CONFIRMED\"}");
            } else if ("cancel".equals(action)) {
                bookingDAO.updateStatus(bookingId, "CANCELLED");
                bookingDAO.updatePaymentStatus(bookingId, "REFUNDED");
                invoiceDAO.updateStatusByBookingId(bookingId, "CANCELLED");
                resp.getWriter().write("{\"success\": true, \"newStatus\": \"CANCELLED\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"success\": false, \"message\": \"Unknown action\"}");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"success\": false, \"message\": \"Internal server error\"}");
        }
    }
}
