<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="/WEB-INF/includes/header.jsp" %>

<!-- Hero Section -->
<section class="hero">
    <h1><fmt:message key="hero.title"/></h1>
    <p><fmt:message key="hero.subtitle"/></p>
    <a href="${pageContext.request.contextPath}/cars" class="btn btn-pink"><fmt:message key="hero.cta"/></a>
</section>

<!-- Categories Section -->
<div class="container">
    <div class="page-header">
        <h1><fmt:message key="category.title"/></h1>
        <p><fmt:message key="category.subtitle"/></p>
    </div>

    <div class="category-grid">

        <!-- Cars -->
        <a href="${pageContext.request.contextPath}/cars?category=Car" class="strict-category-card theme-car" id="category-car">
            <img src="images/cars.jpg" alt="Car">
            <span class="strict-overlay">
                <h3><fmt:message key="category.cars"/></h3>
                <p><fmt:message key="category.cars.desc"/></p>
            </span>
        </a>

        <!-- Trucks -->
        <a href="${pageContext.request.contextPath}/cars?category=Truck" class="strict-category-card theme-truck" id="category-truck">
            <img src="images/truck.jpg" alt="Truck">
            <span class="strict-overlay">
                <h3><fmt:message key="category.trucks"/></h3>
                <p><fmt:message key="category.trucks.desc"/></p>
            </span>
        </a>

        <!-- Motorcycles -->
        <a href="${pageContext.request.contextPath}/cars?category=Motorcycle" class="strict-category-card theme-motorcycle" id="category-motorcycle">
            <img src="images/motor.jpg" alt="Motorcycle">
            <span class="strict-overlay">
                <h3><fmt:message key="category.motorcycles"/></h3>
                <p><fmt:message key="category.motorcycles.desc"/></p>
            </span>
        </a>

        <!-- Minibus -->
        <a href="${pageContext.request.contextPath}/cars?category=Minibus" class="strict-category-card theme-minibus" id="category-minibus">
            <img src="images/bus.jpg" alt="Minibus">
            <span class="strict-overlay">
                <h3><fmt:message key="category.minibuses"/></h3>
                <p><fmt:message key="category.minibuses.desc"/></p>
            </span>
        </a>

    </div>
</div>

<%@ include file="/WEB-INF/includes/footer.jsp" %>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
