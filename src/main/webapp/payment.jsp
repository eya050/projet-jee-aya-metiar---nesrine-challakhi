<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container">

    <div class="page-header">
        <h1>Paiement En Ligne</h1>
        <p>Finalisez votre réservation en toute sécurité</p>
    </div>

    <c:if test="${not empty booking and not empty car}">
        <div class="payment-checkout-layout">

            <!-- LEFT: ORDER SUMMARY -->
            <aside class="payment-order-summary">
                <h3 style="margin-top:0; color: var(--text-main); margin-bottom: 1.5rem;">Résumé de la Commande</h3>

                <div style="display:flex; align-items:center; gap: 1.2rem; margin-bottom: 2rem;">
                    <div style="width: 100px; height: 70px; background: #eef2f6; border-radius: 8px; display:flex; align-items:center; justify-content:center; overflow:hidden;">
                        <img src="${pageContext.request.contextPath}/${car.image}" alt="${car.brand} ${car.model}" style="max-width:100%; max-height:100%; object-fit:contain;" onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/cars.jpg';">
                    </div>
                    <div>
                        <strong style="color:var(--text-main); font-size: 1.1rem;">${car.brand} ${car.model}</strong><br>
                        <span style="color: var(--text-muted); font-size: 0.85rem;">${car.category} &bull; ${car.transmission}</span>
                    </div>
                </div>

                <div class="payment-detail-row">
                    <span>Réservation</span>
                    <span>#BKG-${booking.id}</span>
                </div>
                <div class="payment-detail-row">
                    <span>Date de début</span>
                    <span>${booking.startDate}</span>
                </div>
                <div class="payment-detail-row">
                    <span>Date de fin</span>
                    <span>${booking.endDate}</span>
                </div>
                <div class="payment-detail-row">
                    <span>Client</span>
                    <span>${booking.firstName} ${booking.lastName}</span>
                </div>

                <div class="payment-total-box">
                    <span style="font-size: 0.85rem; text-transform: uppercase; letter-spacing: 1px; color: var(--text-muted);">Total à Payer</span>
                    <div style="font-size: 2.8rem; font-weight: 900; color: var(--text-main); font-family: 'Poppins', sans-serif;">
                        ${booking.totalPrice} <span style="font-size: 1.2rem; color: var(--primary);">DT</span>
                    </div>
                </div>
            </aside>

            <!-- RIGHT: PAYMENT FORM -->
            <main class="payment-form-section">
                <div class="form-container" style="margin:0; max-width:100%; border: 1px solid var(--primary); box-shadow: 0 10px 40px rgba(0,210,255,0.1);">

                    <div style="display:flex; align-items:center; gap: 12px; margin-bottom: 2rem;">
                        <span style="font-size: 2rem;">&#128179;</span>
                        <div>
                            <h2 style="margin: 0; color: var(--text-main);">Informations de Paiement</h2>
                            <p style="color: var(--text-muted); margin: 0; font-size: 0.85rem;">Transaction sécurisée par SSL 256-bit</p>
                        </div>
                    </div>

                    <form action="${pageContext.request.contextPath}/payment" method="post" autocomplete="off">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="bookingId" value="${booking.id}">

                        <div class="form-group">
                            <label>Nom sur la Carte <span style="color:red;">*</span></label>
                            <input type="text" name="cardName" required placeholder="Ex: ALI BEN SALAH" value="${booking.firstName} ${booking.lastName}">
                        </div>

                        <div class="form-group">
                            <label>Numéro de Carte <span style="color:red;">*</span></label>
                            <input type="text" name="payment_ref_num" required placeholder="XXXX XXXX XXXX XXXX" maxlength="19" pattern="[0-9 ]{13,19}" autocomplete="off">
                        </div>

                        <div class="form-row">
                            <div class="form-group">
                                <label>Date d'Expiration <span style="color:red;">*</span></label>
                                <input type="text" name="payment_valid_date" required placeholder="MM/AA" maxlength="5" pattern="[0-9]{2}/[0-9]{2}" autocomplete="off">
                            </div>
                            <div class="form-group">
                                <label>CVV <span style="color:red;">*</span></label>
                                <input type="text" name="payment_sec_code" required placeholder="XXX" maxlength="4" pattern="[0-9]{3,4}" autocomplete="off">
                            </div>
                        </div>

                        <div style="background: rgba(0,210,255,0.05); border: 1px solid rgba(0,210,255,0.15); border-radius: 12px; padding: 1rem 1.5rem; margin: 2rem 0; display:flex; align-items:center; gap: 12px;">
                            <span style="font-size: 1.5rem;">&#128274;</span>
                            <span style="color: var(--text-light); font-size: 0.9rem;">Vos données bancaires sont protégées. Aucune information n'est stockée sur nos serveurs.</span>
                        </div>

                        <button type="submit" class="btn btn-primary" style="width: 100%; font-size: 1.3rem; padding: 1.3rem; box-shadow: var(--shadow-glow); text-transform: uppercase; font-weight: 800; letter-spacing: 1px;">
                            &#128179; Payer ${booking.totalPrice} DT
                        </button>
                    </form>

                    <div style="text-align: center; margin-top: 2rem; display: flex; justify-content: center; gap: 2rem; color: var(--text-muted); font-size: 0.85rem;">
                        <span>&#9989; Visa</span>
                        <span>&#9989; MasterCard</span>
                        <span>&#9989; Carte Bancaire</span>
                    </div>
                </div>
            </main>
        </div>
    </c:if>

</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
