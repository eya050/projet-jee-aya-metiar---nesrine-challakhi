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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Handles the client dashboard.
 * Displays the user's bookings and invoices.
 *
 * GET /dashboard → shows bookings list and invoices list
 */
@WebServlet("/dashboard")
public class DashboardController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDAO bookingDAO = new BookingDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final CarDAO     carDAO     = new CarDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Auth is handled by AuthFilter — user is guaranteed to be authenticated here
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("user");

        // Fetch user's bookings
        List<Booking> bookings = bookingDAO.findByUserId(user.getId());

        // Fetch user's invoices
        List<Invoice> invoices = invoiceDAO.findByUserId(user.getId());

        // FIX: Build carMap by collecting unique car IDs first, then batch-loading
        Map<Integer, Car> carMap = new HashMap<>();
        Set<Integer> carIds = new HashSet<>();
        for (Booking b : bookings) {
            carIds.add(b.getCarId());
        }
        for (int carId : carIds) {
            Car car = carDAO.findById(carId);
            if (car != null) {
                carMap.put(carId, car);
            }
        }

        req.setAttribute("bookings", bookings);
        req.setAttribute("invoices", invoices);
        req.setAttribute("carMap", carMap);
        req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
    }
}
