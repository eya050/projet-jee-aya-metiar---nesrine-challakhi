# DriveElite - Technical Documentation

## 1. Project Overview

**DriveElite** is a premium, web-based vehicle rental platform designed to manage the reservation and billing of a fleet of vehicles (cars, motorcycles, minibuses, trucks). It caters to three distinct types of users:
- **Clients:** Can browse vehicles, filter them by various criteria, make reservations, choose payment methods (Cash or Online), and view their dashboard/invoices.
- **Employers:** Manage the fleet (add, edit, delete vehicles) and manage incoming reservations (confirm or cancel).
- **Admins:** Have full system oversight, primarily focusing on managing Employer accounts.

The application is built using Java Enterprise Edition (JEE) technologies, relying on Servlets for routing and JSP (JavaServer Pages) for dynamic server-side HTML rendering. It uses MySQL as its relational database.

---

## 2. Architecture Explanation

DriveElite follows a classic **Monolithic Model-View-Controller (MVC)** architecture. 

*   **Model:** Represents the data layer and business logic. It consists of Java POJOs (Plain Old Java Objects) in the `com.driveelite.models` package, mapping directly to database tables. The interaction with the database is handled by Data Access Objects (DAOs) in the `com.driveelite.dao` package.
*   **View:** The presentation layer. It uses JSP combined with HTML, CSS, JSTL, and JavaScript. The views are strictly responsible for rendering data passed to them by the controllers.
*   **Controller:** The routing and request-handling layer. Java Servlets in the `com.driveelite.controllers` package intercept HTTP requests, orchestrate the necessary DAO calls, process business logic (e.g., calculating rental days and prices), and forward the response to the appropriate JSP.

The system is highly modular within its monolith constraint:
- **Configuration Layer:** Handles database connection pooling (HikariCP) and startup initialization (`AppInitializer`).
- **Security Layer:** Handled via Java Servlet Filters (`AuthFilter`, `CsrfFilter`) that intercept requests before they reach the controllers.

---

## 3. Folder & File Structure

```text
drive-elite-main/
│
├── src/main/java/com/driveelite/
│   ├── config/             # DBConnection, AppInitializer, Filters (Auth, CSRF)
│   ├── controllers/        # Java Servlets handling HTTP requests
│   ├── dao/                # Data Access Objects (SQL queries)
│   ├── models/             # POJOs (User, Car, Booking, Invoice)
│   └── util/               # Helper utilities (EmailUtil)
│
├── src/main/resources/     # Properties files (db.properties, email.properties)
│
├── src/main/webapp/        # Frontend Resources
│   ├── WEB-INF/
│   │   ├── includes/       # Reusable JSP components (header.jsp)
│   │   └── web.xml         # (Optional) Servlet mappings (using annotations primarily)
│   ├── css/                # style.css (Custom CSS variables, glassmorphism)
│   ├── image/              # Vehicle and UI image assets
│   └── *.jsp               # View templates (index.jsp, book.jsp, dashboard.jsp, etc.)
│
├── pom.xml                 # Maven configuration and dependencies
└── mysql_schema.sql        # Reference database schema
```

---

## 4. Backend Details

The backend is entirely driven by Java Servlets annotated with `@WebServlet`.

**Key Controllers (Routes):**
*   **`CarsController` (`/cars`)**: Fetches the vehicle catalog. Parses complex filter query parameters (category, seats, price ranges) and passes a `CarFilter` object to `CarDAO`.
*   **`BookingController` (`/book`)**: Handles the multi-step reservation process. Computes total rental duration and price dynamically. Handles branching logic based on the user's selected payment method (Cash vs. Online).
*   **`ReservationApiController` (`/api/reservations/*`)**: A RESTful endpoint that accepts `PUT` requests. Used by the Employer dashboard for asynchronous status updates via AJAX, allowing state changes without full page reloads.
*   **`ForgotPasswordController` (`/forgot-password`, `/reset-password`)**: Orchestrates the password recovery flow, generating OTPs and verifying them via session state.
*   **`PreferencesController` (`/preferences`)**: Manages session-based user preferences (Language: EN/FR/AR and Theme: Light/Dark).

**Services (DAOs):**
Instead of a dedicated Service layer, the application uses thick DAOs. 
*   `CarDAO`: Handles complex dynamic SQL generation for filtering. Includes sub-queries to calculate `active_bookings` dynamically.
*   `BookingDAO` & `InvoiceDAO`: Handle transactional record creation.

---

## 5. Frontend Details

The frontend is Server-Side Rendered (SSR) using **JSP**. 

*   **Components:** `header.jsp` is included across all pages. It dynamically adjusts navigation links based on the authenticated user's role and handles the Theme and Language toggles.
*   **UI Flow:** The application emphasizes a modern aesthetic using a custom CSS implementation heavily reliant on CSS Variables (`--primary`, `--bg-dark`). It features a "Glassmorphism" design trend (translucent backgrounds with blur effects).
*   **AJAX Integration:** While mostly SSR, specific interactions are enhanced with JavaScript `fetch` API. For example, in `employer.jsp`, confirming or canceling a reservation triggers a background API call and dynamically updates the DOM badge (e.g., from `PENDING` to `CONFIRMED`) without a page refresh.

---

## 6. Database Design

The application uses **MySQL**. The schema is highly relational.

**Tables:**
1.  **`users`**: `id`, `first_name`, `last_name`, `email`, `password` (BCrypt), `role`.
2.  **`cars`**: `id`, `brand`, `model`, `category`, `sub_category`, `price_per_day`, `image`, `seats`, `transmission`, `fuel_type`, `quantity`, etc. (Rich metadata).
3.  **`bookings`**: `id`, `user_id` (FK), `car_id` (FK), `start_date`, `end_date`, `total_price`, `status` (PENDING, CONFIRMED, CANCELLED), `payment_status` (UNPAID, PAID, CASH_PENDING).
4.  **`invoices`**: `id`, `booking_id` (FK), `total`, `status`, and duplicated historical data (names, vehicle info) to ensure invoice integrity even if the referenced car or user is deleted.

**Relationships:**
- A `User` has many `Bookings`.
- A `Car` has many `Bookings`.
- A `Booking` has one `Invoice`.
- `ON DELETE CASCADE` is utilized for referential integrity.

---

## 7. Authentication & Security

*   **Authentication:** Managed via session cookies. `LoginController` verifies credentials. Passwords are mathematically hashed using **BCrypt** (via `jBCrypt` library) before storage. Plain text passwords are never saved.
*   **Authorization (RBAC):** `AuthFilter` intercepts requests. It enforces Role-Based Access Control. If a `CLIENT` attempts to access `/admin`, the filter blocks the request and redirects to `/login`.
*   **CSRF Protection:** `CsrfFilter` prevents Cross-Site Request Forgery. It generates a unique token stored in the `HttpSession` and injects it into forms. Every state-changing `POST/PUT` request is intercepted to ensure the token matches, securing the app against malicious third-party form submissions.
*   **SQL Injection Prevention:** All DAOs utilize JDBC `PreparedStatement`, which safely escapes user input.

---

## 8. Data Flow (Step-by-Step)

**Example: Creating a Booking (Cash Payment)**
1.  **Client:** Submits the reservation form on `/book.jsp` with date ranges and selects "Paiement en Cash".
2.  **Routing:** `BookingController` intercepts the `POST /book` request.
3.  **Security:** `CsrfFilter` validates the hidden CSRF token in the form. `AuthFilter` verifies the user session.
4.  **Logic:** `BookingController` calculates days between `start_date` and `end_date`, multiplies by `price_per_day`, and creates a `Booking` POJO.
5.  **Database Write:** `BookingDAO.save()` executes an `INSERT INTO bookings` query via a connection from the `HikariCP` pool.
6.  **Branching:** Because the payment method is "Cash", the controller updates the payment status to `CASH_PENDING`.
7.  **Response:** The controller redirects the user via `HTTP 302` to `/dashboard`.
8.  **Render:** `DashboardController` fetches the new booking, forwards to `dashboard.jsp`, which renders the updated list.

---

## 9. Key Features Explanation

*   **Multi-Vehicle Support:** The architecture categorizes vehicles (Cars, Trucks, Motorcycles, Minibuses). The filtering system in `CarDAO` dynamically builds SQL queries based on user selections.
*   **Dual Payment Flow:** The `BookingController` intelligently branches logic. Online payments push the booking state to `UNPAID` and redirect to a gateway simulation. Cash payments mark the state as `CASH_PENDING` and return to the dashboard, allowing Employers to physically collect cash and update the status later.
*   **Automated Invoice Generation:** When a booking transitions to a "paid" state, an immutable `Invoice` record is automatically written to the database, capturing a snapshot of the transaction details at that exact moment in time.

---

## 10. Potential Issues / Improvements

1.  **Lack of a Service Layer:** 
    *   *Issue:* Controllers directly invoke DAOs and handle complex business math.
    *   *Improvement:* Introduce `UserService`, `BookingService`, etc. Move logic like price calculations and state transitions out of the Controller. This makes the code easier to Unit Test.
2.  **Concurrency in Stock Management:**
    *   *Issue:* `availableStock` is calculated dynamically on read (`quantity - active_bookings`). Under heavy load, two users might book the last car simultaneously.
    *   *Improvement:* Implement database-level row locking (`SELECT ... FOR UPDATE`) or optimistic locking during the booking creation transaction.
3.  **Hardcoded Magic Strings:**
    *   *Issue:* Roles (`"ADMIN"`) and Statuses (`"PENDING"`) are hardcoded strings.
    *   *Improvement:* Refactor these to Java `Enum` classes (`Role.ADMIN`, `BookingStatus.PENDING`) for type safety and refactoring ease.

---

## 11. Conclusion

DriveElite is a robust, well-structured Java EE monolithic application. It successfully implements separation of concerns via the MVC pattern, utilizes efficient database connection pooling, and enforces strict security measures (BCrypt, CSRF, RBAC). While it lacks a formal Service layer, the current architecture is highly functional, responsive, and well-suited for its scope. The recent UI modernizations and asynchronous AJAX updates provide a premium user experience.
