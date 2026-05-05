<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<div class="container" style="display: flex; align-items: center; justify-content: center; min-height: 80vh;">
    <div class="form-container reveal-on-load" style="width: 100%; max-width: 550px; padding: 3rem;">
        <div style="text-align: center; margin-bottom: 2rem;">
            <h2 style="font-size: 2.2rem; margin-bottom: 0.5rem; background: linear-gradient(135deg, #fff, var(--accent)); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">Create Account</h2>
            <p style="color: var(--text-muted); font-size: 0.95rem;">Join DriveElite and start renting today</p>
        </div>

        <!-- Error Message -->
        <c:if test="${not empty error}">
            <div class="alert alert-error">
                &#9888; ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="post" id="registerForm">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

            <div class="form-row">
                <div class="form-group">
                    <label for="first_name">First Name</label>
                    <input type="text" id="first_name" name="first_name" required
                           placeholder="John">
                </div>
                <div class="form-group">
                    <label for="last_name">Last Name</label>
                    <input type="text" id="last_name" name="last_name" required
                           placeholder="Doe">
                </div>
            </div>

            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email" id="email" name="email" required
                       placeholder="you@example.com">
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required
                       placeholder="Choose a strong password" pattern=".{6,}" title="Password must be at least 6 characters">
            </div>

            <button type="submit" class="btn btn-pink btn-block" style="margin-top: 2rem;">Create Account</button>

        </form>

        <p style="text-align: center; margin-top: 2rem; color: var(--text-muted); font-size: 0.85rem;">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login" style="color: var(--accent); font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; margin-left: 5px;">Sign In</a>
        </p>
    </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
