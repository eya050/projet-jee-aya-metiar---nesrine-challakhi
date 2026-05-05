<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container">

    <div class="page-header">
        <h1>&#128663; Employer Panel</h1>
        <p>Manage your vehicle fleet and reservations</p>
    </div>

    <!-- ============================================================
         SECTION 1: CAR FLEET MANAGEMENT
         ============================================================ -->
    <div class="dashboard-section">
        <h2>&#128295; Vehicle Fleet Management</h2>

        <!-- Add / Edit Car Form -->
        <div class="admin-form">
        <div class="admin-form-header text-center mb-2">
            <div class="admin-form-avatar">&#128663;</div>
            <c:choose>
                <c:when test="${not empty editCar}">
                    <h3>Edit Vehicle details</h3>
                    <p class="form-subtitle">Modify specifications and pricing for this fleet asset</p>
                </c:when>
                <c:otherwise>
                    <h3>Add New Vehicle</h3>
                    <p class="form-subtitle">Register a new asset to your rental fleet</p>
                </c:otherwise>
            </c:choose>
        </div>

            <form action="${pageContext.request.contextPath}/employer?csrfToken=${sessionScope.csrfToken}" method="post" id="carForm" enctype="multipart/form-data">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                <c:if test="${not empty editCar}">
                    <input type="hidden" name="carId" value="${editCar.id}"/>
                    <!-- Provide the hidden old image if user doesn't upload a new one -->
                    <input type="hidden" name="old_image" value="${editCar.image}"/>
                </c:if>
                <div class="admin-grid">
                    <div class="form-group">
                        <label for="brand">Brand</label>
                        <input type="text" id="brand" name="brand" required
                               placeholder="e.g. BMW"
                               value="${not empty editCar ? editCar.brand : ''}">
                    </div>
                    <div class="form-group">
                        <label for="model">Model</label>
                        <input type="text" id="model" name="model" required
                               placeholder="e.g. Series 5"
                               value="${not empty editCar ? editCar.model : ''}">
                    </div>
                    <div class="form-group">
                        <label for="category">Category</label>
                        <select id="category" name="category" required>
                            <option value="Car" ${not empty editCar && editCar.category == 'Car' ? 'selected' : ''}>Car</option>
                            <option value="Truck" ${not empty editCar && editCar.category == 'Truck' ? 'selected' : ''}>Truck</option>
                            <option value="Motorcycle" ${not empty editCar && editCar.category == 'Motorcycle' ? 'selected' : ''}>Motorcycle</option>
                            <option value="Minibus" ${not empty editCar && editCar.category == 'Minibus' ? 'selected' : ''}>Minibus</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="price_per_day">Price / Day (DT)</label>
                        <input type="number" id="price_per_day" name="price_per_day"
                               required min="1" step="0.01" placeholder="100"
                               value="${not empty editCar ? editCar.pricePerDay : ''}">
                    </div>
                    <div class="form-group">
                        <label for="imageFile">Import Photo of Car</label>
                        <input type="file" id="imageFile" name="imageFile" accept="image/*"
                               style="padding: 0.8rem 1.5rem; background: rgba(0,0,0,0.2);">
                        <c:if test="${not empty editCar && not empty editCar.image}">
                            <small style="color: #94a3b8; display: block; margin-top: 0.5rem;">Current file: ${editCar.image}</small>
                        </c:if>
                    </div>
                    <div class="form-group">
                        <label for="transmission">Transmission</label>
                        <select id="transmission" name="transmission" required>
                            <option value="Manual" ${not empty editCar && editCar.transmission == 'Manual' ? 'selected' : ''}>Manual</option>
                            <option value="Automatic" ${not empty editCar && editCar.transmission == 'Automatic' ? 'selected' : ''}>Automatic</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="fuel_type">Fuel Type</label>
                        <select id="fuel_type" name="fuel_type" required>
                            <option value="Essence" ${not empty editCar && editCar.fuelType == 'Essence' ? 'selected' : ''}>Essence (Petrol)</option>
                            <option value="Diesel" ${not empty editCar && editCar.fuelType == 'Diesel' ? 'selected' : ''}>Diesel</option>
                            <option value="Hybrid" ${not empty editCar && editCar.fuelType == 'Hybrid' ? 'selected' : ''}>Hybrid</option>
                            <option value="Electric" ${not empty editCar && editCar.fuelType == 'Electric' ? 'selected' : ''}>Electric</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="seats">Number of Seats</label>
                        <input type="number" id="seats" name="seats"
                               required min="1" max="50" placeholder="5"
                               value="${not empty editCar && editCar.seats > 0 ? editCar.seats : '5'}">
                    </div>
                    <div class="form-group">
                        <label>Included Features &amp; Add-ons</label>
                        <div style="display: flex; flex-direction: column; gap: 0.5rem; margin-top: 0.5rem; color: #cbd5e1; font-size: 0.9rem;">
                            <label style="text-transform: none; font-weight: normal; font-size: 0.9rem; margin: 0; display:flex; align-items:center; gap:8px;">
                                <input type="checkbox" name="unlimited_mileage" value="true" ${not empty editCar && editCar.unlimitedMileage ? 'checked' : ''} style="width: auto; padding: 0;">
                                Unlimited Mileage
                            </label>
                            <label style="text-transform: none; font-weight: normal; font-size: 0.9rem; margin: 0; display:flex; align-items:center; gap:8px;">
                                <input type="checkbox" name="has_baby_seat" value="true" ${not empty editCar && editCar.hasBabySeat ? 'checked' : ''} style="width: auto; padding: 0;">
                                Baby Seat
                            </label>
                            <label style="text-transform: none; font-weight: normal; font-size: 0.9rem; margin: 0; display:flex; align-items:center; gap:8px;">
                                <input type="checkbox" name="has_child_seat" value="true" ${not empty editCar && editCar.hasChildSeat ? 'checked' : ''} style="width: auto; padding: 0;">
                                Child Seat
                            </label>
                            <label style="text-transform: none; font-weight: normal; font-size: 0.9rem; margin: 0; display:flex; align-items:center; gap:8px;">
                                <input type="checkbox" name="has_gps" value="true" ${not empty editCar && editCar.hasGps ? 'checked' : ''} style="width: auto; padding: 0;">
                                GPS Navigation
                            </label>
                        </div>
                    </div>
                    <div class="form-group" style="display:flex; align-items:flex-end;">
                        <c:choose>
                            <c:when test="${not empty editCar}">
                                <button type="submit" class="btn btn-primary btn-block">Update Vehicle</button>
                            </c:when>
                            <c:otherwise>
                                <button type="submit" class="btn btn-primary btn-block">Add Vehicle</button>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </form>

            <c:if test="${not empty editCar}">
                <div style="margin-top: 0.5rem;">
                    <a href="${pageContext.request.contextPath}/employer" class="btn btn-cyan btn-sm">Cancel Edit</a>
                </div>
            </c:if>
        </div>

        <!-- Vehicle Fleet Table -->
        <c:choose>
            <c:when test="${not empty cars}">
                <div class="table-wrapper">
                    <table id="employer-vehicles-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Brand</th>
                                <th>Model</th>
                                <th>Category</th>
                                <th>Price/Day</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="car" items="${cars}">
                                <tr id="employer-car-${car.id}">
                                    <td>${car.id}</td>
                                    <td>${car.brand}</td>
                                    <td>${car.model}</td>
                                    <td>
                                        <span class="vehicle-category">${car.category}</span>
                                    </td>
                                    <td><strong>${car.pricePerDay} DT</strong></td>
                                    <td>
                                        <div class="flex-gap">
                                            <a href="${pageContext.request.contextPath}/employer?action=editCar&id=${car.id}"
                                               class="btn btn-cyan btn-sm"
                                               id="edit-car-${car.id}">
                                                Edit
                                            </a>
                                            <a href="${pageContext.request.contextPath}/employer?action=deleteCar&id=${car.id}"
                                               class="btn btn-danger btn-sm"
                                               id="delete-car-${car.id}">
                                                Delete
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <span class="empty-icon">&#128663;</span>
                    <p>No vehicles in the fleet yet.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- ============================================================
         SECTION 2: RESERVATION MANAGEMENT
         ============================================================ -->
    <div class="dashboard-section">
        <h2>&#128197; Reservation Management</h2>

        <c:choose>
            <c:when test="${not empty bookings}">
                <div class="table-wrapper">
                    <table id="employer-bookings-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Client</th>
                                <th>Vehicle</th>
                                <th>Start Date</th>
                                <th>End Date</th>
                                <th>Total</th>
                                <th>Status</th>
                                <th>Payment</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="booking" items="${bookings}">
                                <tr id="employer-booking-${booking.id}">
                                    <td>${booking.id}</td>
                                    <td>${booking.firstName} ${booking.lastName}</td>
                                    <td>
                                        <c:if test="${not empty carMap[booking.carId]}">
                                            ${carMap[booking.carId].brand}
                                            ${carMap[booking.carId].model}
                                        </c:if>
                                    </td>
                                    <td>${booking.startDate}</td>
                                    <td>${booking.endDate}</td>
                                    <td><strong>${booking.totalPrice} DT</strong></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${booking.status == 'PENDING'}">
                                                <span id="badge-status-${booking.id}" class="badge badge-pending">Pending</span>
                                            </c:when>
                                            <c:when test="${booking.status == 'CONFIRMED'}">
                                                <span id="badge-status-${booking.id}" class="badge badge-confirmed">Confirmed</span>
                                            </c:when>
                                            <c:when test="${booking.status == 'CANCELLED'}">
                                                <span id="badge-status-${booking.id}" class="badge badge-cancelled">Cancelled</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span id="badge-status-${booking.id}" class="badge">${booking.status}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${booking.paymentStatus == 'PAID'}">
                                                <span class="badge-paid">Paid</span>
                                            </c:when>
                                            <c:when test="${booking.paymentStatus == 'PAID_CASH'}">
                                                <span class="badge-paid">Paid (Cash)</span>
                                            </c:when>
                                            <c:when test="${booking.paymentStatus == 'REFUNDED'}">
                                                <span class="badge-refunded">Refunded</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-unpaid">Unpaid</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="flex-gap">
                                            <button onclick="updateReservationStatus('${booking.id}', 'confirm')"
                                                    class="btn btn-primary btn-sm"
                                                    id="btn-confirm-${booking.id}">
                                                Confirm
                                            </button>
                                            
                                            <button onclick="updateReservationStatus('${booking.id}', 'cancel')"
                                                    class="btn btn-danger btn-sm"
                                                    id="btn-cancel-${booking.id}">
                                                Cancel
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <span class="empty-icon">&#128197;</span>
                    <p>No reservations yet.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

</div>

<script>
async function updateReservationStatus(bookingId, action) {
    const confirmBtn = document.getElementById('btn-confirm-' + bookingId);
    const cancelBtn = document.getElementById('btn-cancel-' + bookingId);
    const badge = document.getElementById('badge-status-' + bookingId);
    const originalText = action === 'confirm' ? confirmBtn.innerText : cancelBtn.innerText;
    
    // Show loading state
    if (action === 'confirm') {
        confirmBtn.innerText = 'Loading...';
        confirmBtn.disabled = true;
        cancelBtn.disabled = true;
    } else {
        cancelBtn.innerText = 'Loading...';
        cancelBtn.disabled = true;
        confirmBtn.disabled = true;
    }

    try {
        const url = '${pageContext.request.contextPath}/api/reservations/' + bookingId + '/' + action;
        const response = await fetch(url, {
            method: 'PUT'
        });
        const result = await response.json();

        if (result.success) {
            // Update UI on success
            if (action === 'confirm') {
                confirmBtn.innerText = 'Confirm';
                confirmBtn.disabled = false;
                cancelBtn.disabled = false;
                
                badge.className = 'badge badge-confirmed';
                badge.innerText = 'Confirmed';
            } else if (action === 'cancel') {
                cancelBtn.innerText = 'Cancel';
                cancelBtn.disabled = false;
                confirmBtn.disabled = false;
                
                badge.className = 'badge badge-cancelled';
                badge.innerText = 'Cancelled';
            }
        } else {
            alert('Failed to update status: ' + result.message);
            // Revert buttons
            if (action === 'confirm') {
                confirmBtn.innerText = 'Confirm';
                confirmBtn.disabled = false;
                cancelBtn.disabled = false;
            } else {
                cancelBtn.innerText = 'Cancel';
                cancelBtn.disabled = false;
                confirmBtn.disabled = false;
            }
        }
    } catch (error) {
        alert('An error occurred. Please try again.');
        console.error(error);
        if (action === 'confirm') {
            confirmBtn.innerText = 'Confirm';
            confirmBtn.disabled = false;
            cancelBtn.disabled = false;
        } else {
            cancelBtn.innerText = 'Cancel';
            cancelBtn.disabled = false;
            confirmBtn.disabled = false;
        }
    }
}
</script>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
