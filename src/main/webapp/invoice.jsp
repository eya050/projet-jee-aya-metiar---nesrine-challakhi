<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container">

    <c:choose>
        <c:when test="${not empty invoice}">
            
            <div class="professional-invoice-wrapper animate-slide-up ${invoice.status == 'CANCELLED' ? 'invoice-cancelled-overlay' : ''}" id="invoice-view">
                
                <!-- TOP HEADER -->
                <div class="invoice-top">
                    <div class="invoice-brand">
                        <span style="font-weight: 900; font-size: 2.2rem; color: #fff;">DRIVE<span style="color: var(--primary);">ELITE</span></span>
                        <div style="color: var(--text-muted); font-size: 0.9rem; margin-top: 5px;">Facture Auto Professionnelle</div>
                    </div>
                    <div class="invoice-status">
                        <h1 style="margin:0; font-size: 2rem; color: #fff;">FACTURE</h1>
                        <span class="invoice-number">#INV-${invoice.id}-2026</span>
                        <c:choose>
                            <c:when test="${invoice.status == 'CANCELLED'}">
                                <span class="badge-invoice-cancelled" style="display:inline-block; margin-top: 8px;">ANNULÉ</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge-valid" style="display:inline-block; margin-top: 8px;">VALIDE</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- CLIENT & RENTAL INFO -->
                <div class="invoice-meta-grid">
                    <div class="meta-box">
                        <h5>Facturé à</h5>
                        <strong>${invoice.firstName} ${invoice.lastName}</strong><br>
                        ${invoice.email}<br>
                        ${invoice.phone}
                    </div>
                    <div class="meta-box" style="text-align: right;">
                        <h5>Détails de Réservation</h5>
                        <strong>Référence:</strong> #BKG-${invoice.bookingId}<br>
                        <strong>Date de début:</strong> ${invoice.startDate}<br>
                        <strong>Date de fin:</strong> ${invoice.endDate}
                    </div>
                </div>

                <!-- BILLING TABLE -->
                <div class="invoice-table-container">
                    <table class="professional-invoice-table">
                        <thead>
                            <tr>
                                <th>Description du Service</th>
                                <th style="text-align: center;">Prix Unitaire (Jour)</th>
                                <th style="text-align: center;">Quantité (Jours)</th>
                                <th style="text-align: right;">Total Ligne</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>
                                    <strong>Location de Véhicule</strong><br>
                                    <span style="color: var(--text-muted); font-size: 0.85rem;">${invoice.vehicleName} (${invoice.category})</span>
                                </td>
                                <td style="text-align: center;">
                                    ${invoice.pricePerDay} DT
                                </td>
                                <td style="text-align: center;">
                                    ${invoice.rentalDays}
                                </td>
                                <td style="text-align: right; font-weight: 600;">
                                    ${invoice.total} DT
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- TOTALS SECTION -->
                <div class="invoice-summary-box">
                    <div class="summary-line">
                        <span>Sous-total</span>
                        <span>${invoice.total} DT</span>
                    </div>
                    <div class="summary-line">
                        <span>TVA (Incluse)</span>
                        <span>0.00 DT</span>
                    </div>
                    <div class="summary-line grand-total">
                        <span>Montant Payé</span>
                        <span>${invoice.total} DT</span>
                    </div>
                </div>

                <div class="invoice-footer-note">
                    Merci d'avoir choisi DriveElite. Le service de paiement automatique garantit l'exactitude de cette facture calculée selon le nombre de jours réel.
                </div>
            </div>

            <!-- ACTIONS / OUTSIDE PRINT -->
            <div class="no-print" style="text-align: center; margin-top: 2rem; display: flex; justify-content: center; gap: 1.5rem; flex-wrap: wrap;">
                <button class="btn btn-primary btn-print" onclick="window.print()" style="padding: 1rem 3rem; font-size: 1.1rem; box-shadow: var(--shadow-glow);">
                    &#128438; Imprimer la Facture
                </button>
                <c:if test="${invoice.status != 'CANCELLED'}">
                    <a href="${pageContext.request.contextPath}/book?action=cancel&id=${invoice.bookingId}" 
                       class="btn btn-danger" style="padding: 1rem 3rem; font-size: 1.1rem;">
                        &#10060; Annuler la Réservation
                    </a>
                </c:if>
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-secondary" style="padding: 1rem 3rem; font-size: 1.1rem;">
                    &#8592; Retour au Dashboard
                </a>
            </div>

        </c:when>
        <c:otherwise>
            <div class="empty-state mt-3">
                <span class="empty-icon">&#128196;</span>
                <p>Invoice not found.</p>
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">
                    Go to Dashboard
                </a>
            </div>
        </c:otherwise>
    </c:choose>

</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
