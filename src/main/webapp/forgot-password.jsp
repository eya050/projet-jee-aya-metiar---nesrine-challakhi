<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container" style="display: flex; align-items: center; justify-content: center; min-height: 75vh;">
    <div class="form-container reveal-on-load" style="width: 100%; max-width: 450px; padding: 3rem;">
        <div style="text-align: center; margin-bottom: 2rem;">
            <h2 style="font-size: 2rem; margin-bottom: 0.5rem;">Mot de passe oublié</h2>
            <p style="color: var(--text-muted); font-size: 0.95rem;">
                Entrez votre adresse e-mail pour réinitialiser votre mot de passe.
            </p>
        </div>

        <c:if test="${not empty error}">
            <div style="background: rgba(255, 0, 127, 0.1); border: 1px solid var(--accent); color: var(--accent); padding: 1rem; border-radius: 8px; margin-bottom: 1.5rem; text-align: center; font-weight: 500;">
                ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/forgot-password" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <div class="form-group" style="margin-bottom: 1.5rem;">
                <label for="email">Adresse E-mail</label>
                <input type="email" id="email" name="email" required placeholder="nom@exemple.com">
            </div>

            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 1rem;">
                Vérifier l'e-mail
            </button>
        </form>

        <div style="text-align: center; margin-top: 2rem; color: var(--text-muted); font-size: 0.9rem;">
            <a href="${pageContext.request.contextPath}/login" style="color: var(--primary); font-weight: 600; text-decoration: none;">&larr; Retour à la connexion</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
