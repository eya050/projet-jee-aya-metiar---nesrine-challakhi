<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container" style="display: flex; align-items: center; justify-content: center; min-height: 75vh;">
    <div class="form-container reveal-on-load" style="width: 100%; max-width: 450px; padding: 3rem;">
        <div style="text-align: center; margin-bottom: 2rem;">
            <h2 style="font-size: 1.8rem; margin-bottom: 0.5rem; background: linear-gradient(135deg, #2d3436, var(--primary)); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">Nouveau mot de passe</h2>
            <p style="color: var(--text-muted); font-size: 0.95rem;">
                Veuillez entrer votre nouveau mot de passe.
            </p>
        </div>

        <c:if test="${not empty error}">
            <div style="background: rgba(255, 0, 127, 0.1); border: 1px solid var(--accent); color: var(--accent); padding: 1rem; border-radius: 8px; margin-bottom: 1.5rem; text-align: center; font-weight: 500;">
                ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/reset-password" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <div class="form-group" style="margin-bottom: 1.5rem;">
                <label for="otp">
                    Code de vérification (par e-mail)
                    <c:if test="${sessionScope.devModeAutoFill}">
                        <span style="color: #10b981; font-weight: bold; margin-left: 8px;">&#10004; Auto-rempli</span>
                    </c:if>
                </label>
                <input type="text" id="otp" name="otp" required placeholder="123456" maxlength="6"
                       value="${sessionScope.devModeAutoFill ? sessionScope.reset_otp : ''}">
            </div>

            <div class="form-group" style="margin-bottom: 1.5rem;">
                <label for="new_password">Nouveau mot de passe</label>
                <input type="password" id="new_password" name="new_password" required placeholder="********">
            </div>

            <div class="form-group" style="margin-bottom: 1.5rem;">
                <label for="confirm_password">Confirmer le mot de passe</label>
                <input type="password" id="confirm_password" name="confirm_password" required placeholder="********">
            </div>

            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 1rem;">
                Réinitialiser le mot de passe
            </button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
