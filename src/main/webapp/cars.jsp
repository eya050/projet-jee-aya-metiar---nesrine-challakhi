<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container">

    <!-- Page Header -->
    <div class="page-header">
        <h1>
            <c:choose>
                <c:when test="${category == 'Car'}">Luxury Cars</c:when>
                <c:when test="${category == 'Truck'}">Heavy Trucks</c:when>
                <c:when test="${category == 'Motorcycle'}">Motorcycles</c:when>
                <c:when test="${category == 'Minibus'}">Minibuses</c:when>
                <c:otherwise>Select a Category</c:otherwise>
            </c:choose>
        </h1>
        <p>Browse and reserve your perfect vehicle</p>
    </div>

    <div class="sidebar-layout">
        <!-- LEFT SIDEBAR -->
        <aside class="sidebar-filter">
            <h3>Filtres</h3>
            <form action="${pageContext.request.contextPath}/cars" method="GET">
                <input type="hidden" name="category" value="${category}">
                <input type="hidden" name="filter_applied" value="true">

                <!-- Transmission -->
                <div class="filter-section">
                    <h4>Transmission</h4>
                    <label><input type="checkbox" name="transmission" value="Automatique" ${filter ne null and filter.transmissions.contains('Automatique') ? 'checked' : ''}> Automatique</label>
                    <label><input type="checkbox" name="transmission" value="Manuelle" ${filter ne null and filter.transmissions.contains('Manuelle') ? 'checked' : ''}> Manuelle</label>
                </div>

                <!-- Kilométrage -->
                <div class="filter-section">
                    <h4>Kilométrage</h4>
                    <label><input type="checkbox" name="unlimitedMileage" value="true" ${filter ne null and filter.unlimitedMileage ? 'checked' : ''}> Illimité</label>
                </div>

                <!-- Options -->
                <div class="filter-section">
                    <h4>Options</h4>
                    <label><input type="checkbox" name="hasBabySeat" value="true" ${filter ne null and filter.hasBabySeat ? 'checked' : ''}> Siège bébé</label>
                    <label><input type="checkbox" name="hasChildSeat" value="true" ${filter ne null and filter.hasChildSeat ? 'checked' : ''}> Siège enfant</label>
                    <label><input type="checkbox" name="hasGps" value="true" ${filter ne null and filter.hasGps ? 'checked' : ''}> GPS</label>
                </div>

                <!-- Nombre de sièges -->
                <div class="filter-section">
                    <h4>Nombre de sièges (Min)</h4>
                    <input type="number" name="minSeats" class="form-control" placeholder="Ex: 2" value="${filter ne null ? filter.minSeats : ''}">
                </div>

                <!-- Carburant -->
                <div class="filter-section">
                    <h4>Type de carburant</h4>
                    <label><input type="checkbox" name="fuelType" value="100 % électrique" ${filter ne null and filter.fuelTypes.contains('100 % électrique') ? 'checked' : ''}> 100 % électrique</label>
                    <label><input type="checkbox" name="fuelType" value="Hybride" ${filter ne null and filter.fuelTypes.contains('Hybride') ? 'checked' : ''}> Hybride</label>
                    <label><input type="checkbox" name="fuelType" value="Hybride rechargeable" ${filter ne null and filter.fuelTypes.contains('Hybride rechargeable') ? 'checked' : ''}> Hybride rechargeable</label>
                    <label><input type="checkbox" name="fuelType" value="Essence ou diesel" ${filter ne null and filter.fuelTypes.contains('Essence ou diesel') ? 'checked' : ''}> Essence ou diesel</label>
                </div>

                <!-- Prix -->
                <div class="filter-section">
                    <h4>Prix (DT)</h4>
                    <div style="display:flex; gap:10px;">
                        <input type="number" name="minPrice" placeholder="Min" class="form-control" value="${filter ne null ? filter.minPrice : ''}">
                        <input type="number" name="maxPrice" placeholder="Max" class="form-control" value="${filter ne null ? filter.maxPrice : ''}">
                    </div>
                </div>

                <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 1rem;">Filtrer</button>
            </form>
        </aside>

        <!-- RIGHT AREA -->
        <main class="filter-results">
            <!-- Category Filter Tabs -->
            <div class="filter-bar">
                <a href="${pageContext.request.contextPath}/cars?category=Car"
                   class="${category == 'Car' ? 'active' : ''}">Cars</a>
                <a href="${pageContext.request.contextPath}/cars?category=Truck"
                   class="${category == 'Truck' ? 'active' : ''}">Trucks</a>
                <a href="${pageContext.request.contextPath}/cars?category=Motorcycle"
                   class="${category == 'Motorcycle' ? 'active' : ''}">Motorcycles</a>
                <a href="${pageContext.request.contextPath}/cars?category=Minibus"
                   class="${category == 'Minibus' ? 'active' : ''}">Minibuses</a>
            </div>

    <!-- Vehicle Grid -->
    <c:choose>
        <c:when test="${not empty cars}">
            <div class="booking-grid">
                <c:forEach var="car" items="${cars}">
                    <div class="booking-row" id="vehicle-${car.id}">
                        
                        <!-- 1. LEFT SIDE (IMAGE & FEATURES) -->
                        <div class="booking-left">
                            <div class="booking-image-wrapper">
                                <img src="${pageContext.request.contextPath}/${car.image}" onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/cars.jpg';" alt="${car.brand} ${car.model}">
                            </div>
                            <div class="booking-features">
                                <span class="booking-feature">&#128100; ${car.seats} Seats</span>
                                <span class="booking-feature">&#9881;&#65039; ${car.transmission}</span>
                                <span class="booking-feature">&#129427; 1L / 1S</span>
                                <span class="booking-feature">&#9981;&#65039; ${car.fuelType}</span>
                                <c:if test="${car.unlimitedMileage}">
                                    <span class="booking-feature">&#128663; Illimité</span>
                                </c:if>
                                <c:if test="${car.hasGps}">
                                    <span class="booking-feature">&#128205; GPS</span>
                                </c:if>
                                <c:if test="${car.hasBabySeat}">
                                    <span class="booking-feature">&#128118; Siège bébé</span>
                                </c:if>
                                <c:if test="${car.hasChildSeat}">
                                    <span class="booking-feature">&#128102; Siège enfant</span>
                                </c:if>
                            </div>
                        </div>

                        <!-- 2. CENTER SIDE (INFO) -->
                        <div class="booking-center">
                            <div class="booking-category">${car.category}</div>
                            <h3 class="booking-title">${car.brand} ${car.model}</h3>
                            <div class="booking-desc">
                                Premium ${car.category.toLowerCase()} perfectly maintained and sanitized. Includes priority customer support, comprehensive roadside assistance, and anti-gravity comfort standards.
                            </div>
                            <ul style="margin-top: 1.5rem; color: #4ade80; list-style: none; padding:0; font-size: 0.9rem; font-weight: 500; display:flex; flex-direction:column; gap:0.5rem;">
                                <li>&#10003; Free Cancellation up to 48 hours</li>
                                <li>&#10003; Instant Booking Confirmation</li>
                            </ul>
                        </div>

                        <!-- 3. RIGHT SIDE (PRICE & CTA) -->
                        <div class="booking-right">
                            <div style="flex:1;"></div>
                            
                            <c:choose>
                                <c:when test="${car.availableStock > 0}">
                                    <div class="booking-price-label" style="color: #f59e0b;">Only ${car.availableStock} cars left!</div>
                                </c:when>
                                <c:otherwise>
                                    <div class="booking-price-label" style="color: #ef4444;">Fully Booked</div>
                                </c:otherwise>
                            </c:choose>

                            <div class="vehicle-price" style="margin: 0; font-size: 2.2rem;">
                                ${car.pricePerDay} <span style="font-size: 1.2rem;">DT</span>
                            </div>
                            <span style="font-size: 0.85rem; color: var(--text-muted); margin-bottom: 2rem;">per day</span>
                            
                            <c:choose>
                                <c:when test="${car.availableStock > 0}">
                                    <a href="${pageContext.request.contextPath}/book?carId=${car.id}" class="btn btn-primary booking-btn">Reserve Now</a>
                                </c:when>
                                <c:otherwise>
                                    <button class="btn booking-btn" style="background: #475569; color: #94a3b8; cursor: not-allowed;" disabled>Unavailable</button>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        
                    </div>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty-state">
                <span class="empty-icon">&#128269;</span>
                <p>No vehicles found. Please select a valid vehicle category above.</p>
            </div>
        </c:otherwise>
    </c:choose>
        </main>
    </div> <!-- end sidebar-layout -->

</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
