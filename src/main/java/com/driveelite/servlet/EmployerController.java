package com.driveelite.servlet;

import com.driveelite.dao.BookingDAO;
import com.driveelite.dao.CarDAO;
import com.driveelite.dao.InvoiceDAO;
import com.driveelite.dao.UserDAO;
import com.driveelite.models.Booking;
import com.driveelite.models.Car;
import com.driveelite.models.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.Part;
import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Employer panel for managing cars and reservations.
 * Only accessible to users with EMPLOYER role.
 *
 * GET  /employer                           → employer dashboard (cars + reservations)
 * GET  /employer?action=deleteCar&id=X     → delete car X
 * GET  /employer?action=editCar&id=X       → show edit form for car X
 * GET  /employer?action=accept&id=X        → accept reservation X
 * GET  /employer?action=cancel&id=X        → cancel reservation X
 * POST /employer                           → add new car (or update if carId present)
 */
@WebServlet("/employer")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 1, // 1 MB
    maxFileSize = 1024 * 1024 * 10,      // 10 MB
    maxRequestSize = 1024 * 1024 * 100   // 100 MB
)
public class EmployerController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CarDAO     carDAO     = new CarDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final UserDAO    userDAO    = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Auth is handled by AuthFilter — user is guaranteed to be EMPLOYER here
        String action = req.getParameter("action");

        // --- Car actions ---
        if ("deleteCar".equals(action)) {
            try {
                int carId = Integer.parseInt(req.getParameter("id"));
                carDAO.delete(carId);
            } catch (NumberFormatException e) {
                // Invalid car ID — ignore, redirect below
            }
            resp.sendRedirect(req.getContextPath() + "/employer");
            return;
        }

        if ("editCar".equals(action)) {
            try {
                int carId = Integer.parseInt(req.getParameter("id"));
                Car car = carDAO.findById(carId);
                req.setAttribute("editCar", car);
            } catch (NumberFormatException e) {
                // Invalid car ID — ignore, show page without edit data
            }
        }

        // --- Reservation actions ---
        if ("accept".equals(action)) {
            try {
                int bookingId = Integer.parseInt(req.getParameter("id"));
                bookingDAO.updateStatus(bookingId, "CONFIRMED");
            } catch (NumberFormatException e) {
                // Invalid booking ID — ignore
            }
            resp.sendRedirect(req.getContextPath() + "/employer");
            return;
        }


        if ("cancel".equals(action)) {
            try {
                int bookingId = Integer.parseInt(req.getParameter("id"));
                bookingDAO.updateStatus(bookingId, "CANCELLED");
                bookingDAO.updatePaymentStatus(bookingId, "REFUNDED");
                invoiceDAO.updateStatusByBookingId(bookingId, "CANCELLED");
            } catch (NumberFormatException e) {
                // Invalid booking ID — ignore
            }
            resp.sendRedirect(req.getContextPath() + "/employer");
            return;
        }


        // --- Load data for dashboard ---
        List<Car> cars = carDAO.findAll();
        req.setAttribute("cars", cars);

        List<Booking> bookings = bookingDAO.findAll();
        req.setAttribute("bookings", bookings);


        // FIX: Build carMap from already-loaded cars list (eliminates N+1 query)
        Map<Integer, Car> carMap = new HashMap<>();
        for (Car car : cars) {
            carMap.put(car.getId(), car);
        }
        req.setAttribute("carMap", carMap);

        req.getRequestDispatcher("/employer.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Auth is handled by AuthFilter — user is guaranteed to be EMPLOYER here

        String carIdParam = req.getParameter("carId");
        String oldImage   = req.getParameter("old_image");
        String brand      = req.getParameter("brand");
        String model      = req.getParameter("model");
        String category   = req.getParameter("category");

        double pricePerDay;
        try {
            pricePerDay = Double.parseDouble(req.getParameter("price_per_day"));
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/employer");
            return;
        }
        
        String transmission = req.getParameter("transmission");
        String fuelType     = req.getParameter("fuel_type");

        int seats = 5;
        try {
            String seatsParam = req.getParameter("seats");
            if (seatsParam != null && !seatsParam.isEmpty()) {
                seats = Integer.parseInt(seatsParam);
            }
        } catch (NumberFormatException e) {
            // Default to 5 seats on invalid input
        }
        
        boolean unlimitedMileage = req.getParameter("unlimited_mileage") != null;
        boolean hasBabySeat      = req.getParameter("has_baby_seat") != null;
        boolean hasChildSeat     = req.getParameter("has_child_seat") != null;
        boolean hasGps           = req.getParameter("has_gps") != null;

        int quantity = 1;
        try {
            String quantityParam = req.getParameter("quantity");
            if (quantityParam != null && !quantityParam.isEmpty()) {
                quantity = Integer.parseInt(quantityParam);
            }
        } catch (NumberFormatException e) {
            // Default to 1 on invalid input
        }

        // Process File Upload
        String finalImageName = (oldImage != null && !oldImage.trim().isEmpty()) ? oldImage : category.toLowerCase() + ".jpg";
        Part filePart = req.getPart("imageFile");
        if (filePart != null && filePart.getSize() > 0) {
            String submittedFileName = filePart.getSubmittedFileName();
            if (submittedFileName != null && !submittedFileName.isEmpty()) {
                finalImageName = Paths.get(submittedFileName).getFileName().toString();
                // Save to context dir (note: in production, save to an external directory)
                String uploadPath = req.getServletContext().getRealPath("") + File.separator + "images" + File.separator + "cars";
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();
                filePart.write(uploadPath + File.separator + finalImageName);
            }
        }

        if (carIdParam != null && !carIdParam.isEmpty()) {
            // --- Update existing car ---
            try {
                int carId = Integer.parseInt(carIdParam);
                Car car = carDAO.findById(carId);
                if (car != null) {
                    populateCarFields(car, brand, model, category, pricePerDay,
                            finalImageName, transmission, fuelType, seats,
                            unlimitedMileage, hasBabySeat, hasChildSeat, hasGps, quantity);
                    carDAO.update(car);
                }
            } catch (NumberFormatException e) {
                // Invalid car ID — ignore, redirect below
            }
        } else {
            // --- Add new car ---
            Car car = new Car();
            populateCarFields(car, brand, model, category, pricePerDay,
                    finalImageName, transmission, fuelType, seats,
                    unlimitedMileage, hasBabySeat, hasChildSeat, hasGps, quantity);
            carDAO.save(car);
        }

        resp.sendRedirect(req.getContextPath() + "/employer");
    }

    /** Populates all car fields from form data. Used by both create and update paths. */
    private void populateCarFields(Car car, String brand, String model, String category,
            double pricePerDay, String image, String transmission, String fuelType,
            int seats, boolean unlimitedMileage, boolean hasBabySeat,
            boolean hasChildSeat, boolean hasGps, int quantity) {
        car.setBrand(brand);
        car.setModel(model);
        car.setCategory(category);
        car.setPricePerDay(pricePerDay);
        car.setImage(image);
        car.setTransmission(transmission);
        car.setFuelType(fuelType);
        car.setSeats(seats);
        car.setUnlimitedMileage(unlimitedMileage);
        car.setHasBabySeat(hasBabySeat);
        car.setHasChildSeat(hasChildSeat);
        car.setHasGps(hasGps);
        car.setQuantity(quantity);
    }
}
