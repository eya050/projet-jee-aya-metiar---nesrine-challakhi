package com.driveelite.servlet;

import com.driveelite.dao.CarDAO;
import com.driveelite.models.Car;
import com.driveelite.models.CarFilter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Handles vehicle listing and category filtering.
 * GET /cars             → all vehicles
 * GET /cars?category=X  → filtered by category
 */
@WebServlet("/cars")
public class CarsController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CarDAO carDAO = new CarDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String category = req.getParameter("category");
        List<Car> cars;

        if (category == null || category.isEmpty()) {
            cars = carDAO.findAll();
        } else {
            boolean hasFilters = req.getParameter("filter_applied") != null;

            if (hasFilters) {
                CarFilter filter = new CarFilter();
                filter.setCategory(category);
                
                String[] subcategories = req.getParameterValues("subCategory");
                if (subcategories != null) filter.setSubCategories(Arrays.asList(subcategories));
                
                String[] transmissions = req.getParameterValues("transmission");
                if (transmissions != null) filter.setTransmissions(Arrays.asList(transmissions));
                
                String[] fuelTypes = req.getParameterValues("fuelType");
                if (fuelTypes != null) filter.setFuelTypes(Arrays.asList(fuelTypes));

                String unlimitedMileage = req.getParameter("unlimitedMileage");
                if (unlimitedMileage != null && unlimitedMileage.equals("true")) filter.setUnlimitedMileage(true);

                String hasBabySeat = req.getParameter("hasBabySeat");
                if (hasBabySeat != null && hasBabySeat.equals("true")) filter.setHasBabySeat(true);

                String hasChildSeat = req.getParameter("hasChildSeat");
                if (hasChildSeat != null && hasChildSeat.equals("true")) filter.setHasChildSeat(true);

                String hasGps = req.getParameter("hasGps");
                if (hasGps != null && hasGps.equals("true")) filter.setHasGps(true);

                try {
                    String minSeats = req.getParameter("minSeats");
                    if (minSeats != null && !minSeats.isEmpty()) filter.setMinSeats(Integer.parseInt(minSeats));
                } catch (NumberFormatException e) {
                    // Invalid minSeats — ignore filter
                }

                try {
                    String minPrice = req.getParameter("minPrice");
                    if (minPrice != null && !minPrice.isEmpty()) filter.setMinPrice(Double.parseDouble(minPrice));
                } catch (NumberFormatException e) {
                    // Invalid minPrice — ignore filter
                }

                try {
                    String maxPrice = req.getParameter("maxPrice");
                    if (maxPrice != null && !maxPrice.isEmpty()) filter.setMaxPrice(Double.parseDouble(maxPrice));
                } catch (NumberFormatException e) {
                    // Invalid maxPrice — ignore filter
                }

                cars = carDAO.filterCars(filter);
                req.setAttribute("filter", filter);
            } else {
                cars = carDAO.findByCategory(category);
            }
            req.setAttribute("category", category);
        }

        req.setAttribute("cars", cars);
        req.getRequestDispatcher("/cars.jsp").forward(req, resp);
    }
}
