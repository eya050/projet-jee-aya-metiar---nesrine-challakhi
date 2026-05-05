<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container">
    <div class="page-header" style="text-align: center; margin-top: 2rem;">
        <h1>Contactez-nous</h1>
        <p>Avez-vous une question ? Envoyez-nous un message !</p>
    </div>

    <div style="max-width: 600px; margin: 0 auto; padding: 2rem; background: var(--bg-card); border-radius: 12px; box-shadow: var(--shadow-sm);">
        <c:if test="${not empty successMessage}">
            <div style="background-color: #d4edda; color: #155724; padding: 1rem; margin-bottom: 1rem; border-radius: 6px; border-left: 5px solid #28a745;">
                <span style="font-size: 1.2rem; margin-right: 8px;">✅</span>
                ${successMessage}
            </div>
        </c:if>

        <c:if test="${not empty errorMessage}">
            <div style="background-color: #f8d7da; color: #721c24; padding: 1rem; margin-bottom: 1rem; border-radius: 6px; border-left: 5px solid #dc3545;">
                <span style="font-size: 1.2rem; margin-right: 8px;">⚠️</span>
                ${errorMessage}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/contact" method="POST">
            <div class="form-group" style="margin-bottom: 1.5rem;">
                <label for="name" style="display: block; margin-bottom: 0.5rem; font-weight: bold;">Votre Nom</label>
                <input type="text" id="name" name="name" required placeholder="Ex: Ali Tounsi" 
                       style="width: 100%; padding: 0.8rem; border: 1px solid var(--border-color); border-radius: 6px; background: var(--bg-main); color: var(--text-main);">
            </div>

            <div class="form-group" style="margin-bottom: 1.5rem;">
                <label for="email" style="display: block; margin-bottom: 0.5rem; font-weight: bold;">Adresse E-mail</label>
                <input type="email" id="email" name="email" required placeholder="Ex: ali@exemple.com"
                       style="width: 100%; padding: 0.8rem; border: 1px solid var(--border-color); border-radius: 6px; background: var(--bg-main); color: var(--text-main);">
            </div>

            <div class="form-group" style="margin-bottom: 1.5rem;">
                <label for="message" style="display: block; margin-bottom: 0.5rem; font-weight: bold;">Votre Message</label>
                <textarea id="message" name="message" required rows="5" placeholder="Écrivez votre message ici..."
                          style="width: 100%; padding: 0.8rem; border: 1px solid var(--border-color); border-radius: 6px; background: var(--bg-main); color: var(--text-main); resize: vertical;"></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; padding: 1rem; font-size: 1.1rem; font-weight: bold;">
                Envoyer le message ✉️
            </button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>
