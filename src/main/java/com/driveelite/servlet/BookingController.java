package com.driveelite.servlet;

import com.driveelite.dao.BookingDAO;
import com.driveelite.dao.CarDAO;
import com.driveelite.dao.InvoiceDAO;
import com.driveelite.models.Booking;
import com.driveelite.models.Car;

import com.driveelite.models.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Handles booking operations.
 * GET  /book?carId=X         → shows booking form for car X
 * GET  /book?action=cancel&id=X → cancels booking X
 * POST /book                  → saves booking + creates invoice
 */
@WebServlet("/book")
public class BookingController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CarDAO     carDAO     = new CarDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Auth is handled by AuthFilter — user is guaranteed to be authenticated here

        // Handle cancel action — also cancels the linked invoice
        String action = req.getParameter("action");
        if ("cancel".equals(action)) {
            try {
                int bookingId = Integer.parseInt(req.getParameter("id"));
                bookingDAO.updateStatus(bookingId, "CANCELLED");
                bookingDAO.updatePaymentStatus(bookingId, "REFUNDED");
                invoiceDAO.updateStatusByBookingId(bookingId, "CANCELLED");
            } catch (NumberFormatException e) {
                // Invalid booking ID — ignore, redirect to dashboard
            }
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        // Show booking form for selected car
        try {
            int carId = Integer.parseInt(req.getParameter("carId"));
            Car car = carDAO.findById(carId);
            if (car == null) {
                resp.sendRedirect(req.getContextPath() + "/cars");
                return;
            }
            req.setAttribute("car", car);
            req.getRequestDispatcher("/book.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/cars");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("user");

        // Read form data
        int carId;
        try {
            carId = Integer.parseInt(req.getParameter("carId"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/cars");
            return;
        }

        String firstName = req.getParameter("first_name");
        String lastName  = req.getParameter("last_name");
        String email     = req.getParameter("email");
        String phone     = req.getParameter("phone");
        String startDate = req.getParameter("start_date");
        String endDate   = req.getParameter("end_date");

        // Fetch car to get price and check availability
        Car car = carDAO.findById(carId);
        if (car == null) {
            resp.sendRedirect(req.getContextPath() + "/cars");
            return;
        }

        // --- Input Validation ---
        StringBuilder errors = new StringBuilder();

        if (firstName == null || firstName.trim().isEmpty()) {
            errors.append("First name is required. ");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            errors.append("Last name is required. ");
        }
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            errors.append("Valid email is required. ");
        }
        if (phone == null || !phone.matches("^[+]?[0-9\\s()-]{7,20}$")) {
            errors.append("Valid phone number is required. ");
        }
        if (startDate == null || startDate.trim().isEmpty()) {
            errors.append("Start date is required. ");
        }
        if (endDate == null || endDate.trim().isEmpty()) {
            errors.append("End date is required. ");
        }

        if (errors.length() > 0) {
            req.setAttribute("error", errors.toString().trim());
            req.setAttribute("car", car);
            req.getRequestDispatcher("/book.jsp").forward(req, resp);
            return;
        }

        // --- Availability Check ---
        if (car.getAvailableStock() <= 0) {
            req.setAttribute("error", "Sorry, this vehicle is currently not available. All units are booked.");
            req.setAttribute("car", car);
            req.getRequestDispatcher("/book.jsp").forward(req, resp);
            return;
        }

        // Calculate number of days
        long days;
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end   = LocalDate.parse(endDate);

            // Validate date logic
            if (start.isBefore(LocalDate.now())) {
                req.setAttribute("error", "Start date cannot be in the past.");
                req.setAttribute("car", car);
                req.getRequestDispatcher("/book.jsp").forward(req, resp);
                return;
            }

            days = ChronoUnit.DAYS.between(start, end);
            if (days <= 0) {
                days = 1; // Minimum 1 day
            }
        } catch (Exception e) {
            req.setAttribute("error", "Invalid date format. Please use YYYY-MM-DD.");
            req.setAttribute("car", car);
            req.getRequestDispatcher("/book.jsp").forward(req, resp);
            return;
        }

        // Calculate total price
        double totalPrice = days * car.getPricePerDay();

        // Save booking with PENDING status
        Booking booking = new Booking();
        booking.setUserId(user.getId());
        booking.setCarId(carId);
        booking.setFirstName(firstName.trim());
        booking.setLastName(lastName.trim());
        booking.setEmail(email.trim());
        booking.setPhone(phone.trim());
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setTotalPrice(totalPrice);
        booking.setStatus("PENDING");

        // Read payment method choice
        String paymentMethod = req.getParameter("payment_method");

        if ("cash".equals(paymentMethod)) {
            // Cash payment: save as CASH_PENDING, redirect to dashboard
            booking.setPaymentStatus("CASH_PENDING");
            bookingDAO.save(booking);
            session.setAttribute("success", "Réservation créée avec succès ! Vous paierez en cash à l'agence.");
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } else {
            // Online payment: save as UNPAID, redirect to payment page
            booking.setPaymentStatus("UNPAID");
            int bookingId = bookingDAO.save(booking);
            resp.sendRedirect(req.getContextPath() + "/payment?bookingId=" + bookingId);
        }
    }
}
