<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container" style="display: flex; align-items: center; justify-content: center; min-height: 75vh;">
    <div class="form-container reveal-on-load" style="width: 100%; max-width: 450px; padding: 3rem;">
        <div style="text-align: center; margin-bottom: 2rem;">
            <h2 style="font-size: 2.2rem; margin-bottom: 0.5rem; background: linear-gradient(135deg, #fff, var(--primary)); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">Welcome Back</h2>
            <p style="color: var(--text-muted); font-size: 0.95rem;">Sign in to your DriveElite account</p>
        </div>

        <!-- Error Message -->
        <c:if test="${not empty error}">
            <div class="alert alert-error">
                &#9888; ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" id="loginForm">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email" id="email" name="email" required
                       placeholder="you@example.com">
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required
                       placeholder="Enter your password">
            </div>

            <div style="text-align: right; margin-top: -1rem; margin-bottom: 1.5rem;">
                <a href="${pageContext.request.contextPath}/forgot-password" style="color: var(--text-muted); font-size: 0.85rem; text-decoration: none;">Oublié mot de passe ?</a>
            </div>

            <button type="submit" class="btn btn-primary btn-block" style="margin-top: 2rem;">Sign In</button>

        </form>

        <p style="text-align: center; margin-top: 2rem; color: var(--text-muted); font-size: 0.85rem;">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/register" style="color: var(--primary); font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; margin-left: 5px;">Create one</a>
        </p>
    </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
