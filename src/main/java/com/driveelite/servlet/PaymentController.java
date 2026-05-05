package com.driveelite.servlet;

import com.driveelite.dao.BookingDAO;
import com.driveelite.dao.CarDAO;
import com.driveelite.dao.InvoiceDAO;
import com.driveelite.models.Booking;
import com.driveelite.models.Car;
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
 * Handles the online payment flow.
 * GET  /payment?bookingId=X  → shows payment form
 * POST /payment               → processes payment, creates invoice, redirects
 */
@WebServlet("/payment")
public class PaymentController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDAO bookingDAO = new BookingDAO();
    private final CarDAO     carDAO     = new CarDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int bookingId;
        try {
            bookingId = Integer.parseInt(req.getParameter("bookingId"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        Car car = carDAO.findById(booking.getCarId());

        req.setAttribute("booking", booking);
        req.setAttribute("car", car);
        req.getRequestDispatcher("/payment.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int bookingId;
        try {
            bookingId = Integer.parseInt(req.getParameter("bookingId"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        Car car = carDAO.findById(booking.getCarId());

        // Mark booking as CONFIRMED + PAID
        bookingDAO.updateStatus(bookingId, "CONFIRMED");
        bookingDAO.updatePaymentStatus(bookingId, "PAID");

        // Create invoice after successful payment
        Invoice invoice = new Invoice();
        invoice.setBookingId(bookingId);
        invoice.setFirstName(booking.getFirstName());
        invoice.setLastName(booking.getLastName());
        invoice.setEmail(booking.getEmail());
        invoice.setPhone(booking.getPhone());
        invoice.setVehicleName(car.getBrand() + " " + car.getModel());
        invoice.setCategory(car.getCategory());
        invoice.setStartDate(booking.getStartDate());
        invoice.setEndDate(booking.getEndDate());
        invoice.setTotal(booking.getTotalPrice());
        invoice.setStatus("VALID");

        invoiceDAO.save(invoice);

        // Redirect to the invoice page
        resp.sendRedirect(req.getContextPath() + "/invoice?bookingId=" + bookingId);
    }
}
