<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container">

    <!-- Greeting -->
    <div class="dashboard-greeting">
        Welcome back, <span>${sessionScope.user.firstName} ${sessionScope.user.lastName}</span>
    </div>
    <p class="mb-3" style="color: var(--text-light);">
        Manage your bookings and invoices from your personal dashboard.
    </p>

    <!-- ============================================================
         BOOKINGS SECTION
         ============================================================ -->
    <div class="dashboard-section">
        <h2>My Bookings</h2>

        <c:choose>
            <c:when test="${not empty bookings}">
                <div class="table-wrapper">
                    <table id="bookings-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Vehicle</th>
                                <th>Start Date</th>
                                <th>End Date</th>
                                <th>Total</th>
                                <th>Statut</th>
                                <th>Paiement</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="booking" items="${bookings}">
                                <tr id="booking-row-${booking.id}">
                                    <td>${booking.id}</td>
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
                                                <span class="badge badge-pending">Pending</span>
                                            </c:when>
                                            <c:when test="${booking.status == 'CONFIRMED'}">
                                                <span class="badge badge-confirmed">Confirmed</span>
                                            </c:when>
                                            <c:when test="${booking.status == 'CANCELLED'}">
                                                <span class="badge badge-cancelled">Cancelled</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge">${booking.status}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${booking.paymentStatus == 'PAID'}">
                                                <span class="badge-paid">Payé</span>
                                            </c:when>
                                            <c:when test="${booking.paymentStatus == 'REFUNDED'}">
                                                <span class="badge-refunded">Remboursé</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-unpaid">Non Payé</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="flex-gap">
                                            <!-- View Invoice -->
                                            <c:if test="${booking.paymentStatus == 'PAID'}">
                                                <a href="${pageContext.request.contextPath}/invoice?bookingId=${booking.id}"
                                                   class="btn btn-cyan btn-sm"
                                                   id="view-invoice-${booking.id}">
                                                    Facture
                                                </a>
                                            </c:if>
                                            <!-- Pay Now (only if UNPAID and not CANCELLED) -->
                                            <c:if test="${booking.paymentStatus == 'UNPAID' and booking.status != 'CANCELLED'}">
                                                <a href="${pageContext.request.contextPath}/payment?bookingId=${booking.id}"
                                                   class="btn btn-primary btn-sm"
                                                   id="pay-${booking.id}">
                                                    Payer
                                                </a>
                                            </c:if>
                                            <!-- Cancel (only if not already cancelled) -->
                                            <c:if test="${booking.status != 'CANCELLED'}">
                                                <a href="${pageContext.request.contextPath}/book?action=cancel&id=${booking.id}"
                                                   class="btn btn-danger btn-sm"
                                                   id="cancel-${booking.id}">
                                                    Annuler
                                                </a>
                                            </c:if>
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
                    <p>You haven't made any bookings yet.</p>
                    <a href="${pageContext.request.contextPath}/cars" class="btn btn-primary">
                        Browse Vehicles
                    </a>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- ============================================================
         INVOICES SECTION
         ============================================================ -->
    <div class="dashboard-section">
        <h2>My Invoices</h2>

        <c:choose>
            <c:when test="${not empty invoices}">
                <div class="table-wrapper">
                    <table id="invoices-table">
                        <thead>
                            <tr>
                                <th>Facture #</th>
                                <th>Véhicule</th>
                                <th>Catégorie</th>
                                <th>Début</th>
                                <th>Fin</th>
                                <th>Total</th>
                                <th>Statut</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="inv" items="${invoices}">
                                <tr id="invoice-row-${inv.id}">
                                    <td>#${inv.id}</td>
                                    <td>${inv.vehicleName}</td>
                                    <td>
                                        <span class="vehicle-category">${inv.category}</span>
                                    </td>
                                    <td>${inv.startDate}</td>
                                    <td>${inv.endDate}</td>
                                    <td><strong>${inv.total} DT</strong></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${inv.status == 'CANCELLED'}">
                                                <span class="badge-invoice-cancelled">Annulée</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-valid">Valide</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="flex-gap">
                                            <a href="${pageContext.request.contextPath}/invoice?id=${inv.id}"
                                               class="btn btn-primary btn-sm"
                                               id="open-invoice-${inv.id}">
                                                Voir
                                            </a>
                                            <c:if test="${inv.status != 'CANCELLED'}">
                                                <a href="${pageContext.request.contextPath}/book?action=cancel&id=${inv.bookingId}"
                                                   class="btn btn-danger btn-sm">
                                                    Annuler
                                                </a>
                                            </c:if>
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
                    <span class="empty-icon">&#128196;</span>
                    <p>No invoices yet.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
