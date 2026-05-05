<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container">

    <div class="page-header">
        <h1>Book Your Vehicle</h1>
        <p>Fill in the details to complete your reservation</p>
    </div>

    <div class="booking-checkout-layout">
        <!-- LEFT: VEHICLE SUMMARY -->
        <c:if test="${not empty car}">
            <aside class="checkout-vehicle-summary">
                <div class="checkout-image-wrapper">
                    <img src="${pageContext.request.contextPath}/${car.image}" alt="${car.brand} ${car.model}" onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/cars.jpg';">
                </div>
                <div class="checkout-vehicle-info">
                    <span class="booking-category">${car.category} &bull; ${car.subCategory}</span>
                    <h2 class="booking-title" style="font-size: 1.8rem; margin: 0.5rem 0;">${car.brand} ${car.model}</h2>
                    
                    <div class="booking-features" style="justify-content: flex-start; margin: 1rem 0; padding: 0; background: transparent; gap: 1rem;">
                        <span class="booking-feature">&#128100; ${car.seats} Places</span>
                        <span class="booking-feature">&#9881;&#65039; ${car.transmission}</span>
                        <span class="booking-feature">&#9981;&#65039; ${car.fuelType}</span>
                    </div>

                    <ul style="color: #4ade80; list-style: none; padding:0; font-size: 0.95rem; font-weight: 500; margin-bottom: 2rem; display:flex; flex-direction:column; gap:0.5rem;">
                        <li>&#10003; Kilométrage Illimité</li>
                        <li>&#10003; Annulation Gratuite jusqu'à 48h</li>
                        <li>&#10003; Assurance de Base Incluse</li>
                    </ul>

                    <div class="checkout-price-box">
                        <div style="font-size: 0.85rem; color: var(--text-muted); text-transform: uppercase; letter-spacing: 1px; margin-bottom: 0.2rem;">Tarif de Location</div>
                        <div style="font-size: 2.5rem; font-weight: 900; color: var(--text-main); font-family: 'Poppins', sans-serif;">
                            ${car.pricePerDay} <span style="font-size: 1.2rem; color: var(--primary);">DT / jour</span>
                        </div>
                    </div>
                </div>
            </aside>
        </c:if>

        <!-- RIGHT: BOOKING FORM -->
        <main class="checkout-form-section">
            <div class="form-container" style="margin: 0; max-width: 100%; border: 1px solid var(--primary); box-shadow: 0 10px 40px rgba(0,210,255,0.1);">
                <h2 style="margin-bottom: 0.5rem; color: var(--text-main);">Détails du Conducteur</h2>
                <p style="color: var(--text-muted); margin-bottom: 2rem; font-size: 0.9rem;">Veuillez renseigner vos informations pour le contrat.</p>
                
                <form action="${pageContext.request.contextPath}/book" method="post" id="bookingForm">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                    <input type="hidden" name="carId" value="${car.id}">

                    <div class="form-row">
                        <div class="form-group">
                            <label>Prénom <span style="color:red;">*</span></label>
                            <input type="text" name="first_name" required placeholder="Ex: Ali" value="${sessionScope.user.firstName}">
                        </div>
                        <div class="form-group">
                            <label>Nom <span style="color:red;">*</span></label>
                            <input type="text" name="last_name" required placeholder="Ex: Ben Salah" value="${sessionScope.user.lastName}">
                        </div>
                    </div>

                    <div class="form-group">
                        <label>Email <span style="color:red;">*</span></label>
                        <input type="email" name="email" required placeholder="contact@example.com" value="${sessionScope.user.email}">
                    </div>

                    <div class="form-group">
                        <label>Numéro de Téléphone <span style="color:red;">*</span></label>
                        <input type="tel" name="phone" required placeholder="+216 XX XXX XXX">
                    </div>

                    <h2 style="margin: 2.5rem 0 0.5rem 0; color: var(--text-main);">Période de Location</h2>
                    <p style="color: var(--text-muted); margin-bottom: 2rem; font-size: 0.9rem;">Sélectionnez les dates de retrait et de retour.</p>
                    
                    <div class="form-row">
                        <div class="form-group">
                            <label>Date de Début <span style="color:red;">*</span></label>
                            <input type="date" name="start_date" required>
                        </div>
                        <div class="form-group">
                            <label>Date de Fin <span style="color:red;">*</span></label>
                            <input type="date" name="end_date" required>
                        </div>
                    </div>

                    <h2 style="margin: 2.5rem 0 0.5rem 0; color: var(--text-main);">Mode de Paiement</h2>
                    <p style="color: var(--text-muted); margin-bottom: 1.5rem; font-size: 0.9rem;">Choisissez comment vous souhaitez payer.</p>

                    <div class="payment-method-selector">
                        <label class="payment-method-option selected" id="label-online">
                            <input type="radio" name="payment_method" value="online" checked onchange="togglePaymentMethod()">
                            <span class="payment-method-icon" style="display:block">&#128179;</span>
                            <span class="payment-method-info" style="display:block">
                                <strong>Paiement en Ligne</strong>
                                <span>Carte bancaire (Visa, MasterCard)</span>
                            </span>
                            <span class="payment-method-check" style="display:block">&#10003;</span>
                        </label>
                        <label class="payment-method-option" id="label-cash">
                            <input type="radio" name="payment_method" value="cash" onchange="togglePaymentMethod()">
                            <span class="payment-method-icon" style="display:block">&#128176;</span>
                            <span class="payment-method-info" style="display:block">
                                <strong>Paiement en Cash</strong>
                                <span>Payez à l'agence lors du retrait</span>
                            </span>
                            <span class="payment-method-check" style="display:block">&#10003;</span>
                        </label>
                    </div>

                    <button type="submit" class="btn btn-primary" id="bookingSubmitBtn" style="width: 100%; font-size: 1.2rem; padding: 1.2rem; margin-top: 1.5rem; box-shadow: var(--shadow-glow); text-transform: uppercase; font-weight: 800; letter-spacing: 1px;">
                        &#128179; Procéder au Paiement en Ligne
                    </button>
                    
                    <div style="text-align: center; margin-top: 1.5rem; color: var(--text-muted); font-size: 0.85rem; display: flex; align-items: center; justify-content: center; gap: 8px;">
                        <span style="font-size: 1.2rem;">&#128274;</span> Réservation sécurisée et protégée.
                    </div>
                </form>

                <script>
                function togglePaymentMethod() {
                    var online = document.querySelector('input[value="online"]');
                    var labelOnline = document.getElementById('label-online');
                    var labelCash = document.getElementById('label-cash');
                    var btn = document.getElementById('bookingSubmitBtn');
                    
                    if (online.checked) {
                        labelOnline.classList.add('selected');
                        labelCash.classList.remove('selected');
                        btn.innerHTML = '&#128179; Procéder au Paiement en Ligne';
                    } else {
                        labelCash.classList.add('selected');
                        labelOnline.classList.remove('selected');
                        btn.innerHTML = '&#128176; Confirmer (Paiement Cash)';
                    }
                }
                </script>
            </div>
        </main>
    </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
