<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:if test="${empty sessionScope.lang}"><c:set var="lang" value="en" scope="session"/></c:if>
<c:if test="${empty sessionScope.theme}"><c:set var="theme" value="dark" scope="session"/></c:if>
<fmt:setLocale value="${sessionScope.lang}"/>
<fmt:setBundle basename="messages"/>
<!DOCTYPE html>
<html lang="${sessionScope.lang}" dir="${sessionScope.lang == 'ar' ? 'rtl' : 'ltr'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="DriveElite - Premium multi-vehicle rental platform.">
    <title>DriveElite - Premium Vehicle Rental</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body data-theme="${sessionScope.theme}">

<!-- Navigation Bar -->
<nav class="navbar">
    <a href="${pageContext.request.contextPath}/" class="logo">Drive<span>Elite</span></a>
    <ul class="nav-links">
        <li><a href="${pageContext.request.contextPath}/"><fmt:message key="nav.home"/></a></li>
        <li><a href="${pageContext.request.contextPath}/cars"><fmt:message key="nav.vehicles"/></a></li>
        <li><a href="${pageContext.request.contextPath}/contact">Contact</a></li>
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <c:choose>
                    <c:when test="${sessionScope.user.role == 'ADMIN'}">
                        <li><a href="${pageContext.request.contextPath}/admin"><fmt:message key="nav.admin"/></a></li>
                    </c:when>
                    <c:when test="${sessionScope.user.role == 'EMPLOYER'}">
                        <li><a href="${pageContext.request.contextPath}/employer"><fmt:message key="nav.employer"/></a></li>
                    </c:when>
                    <c:otherwise>
                        <li><a href="${pageContext.request.contextPath}/dashboard"><fmt:message key="nav.dashboard"/></a></li>
                    </c:otherwise>
                </c:choose>
                <li><a href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout"/></a></li>
            </c:when>
            <c:otherwise>
                <li><a href="${pageContext.request.contextPath}/login"><fmt:message key="nav.login"/></a></li>
                <li><a href="${pageContext.request.contextPath}/register"><fmt:message key="nav.register"/></a></li>
            </c:otherwise>
        </c:choose>

        <!-- THEME TOGGLE -->
        <li class="nav-pref-separator"></li>
        <li class="nav-pref">
            <c:choose>
                <c:when test="${sessionScope.theme == 'light'}">
                    <a href="${pageContext.request.contextPath}/preferences?theme=dark" class="pref-btn" title="Mode Sombre">&#9790;</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/preferences?theme=light" class="pref-btn" title="Mode Clair">&#9788;</a>
                </c:otherwise>
            </c:choose>
        </li>

        <!-- LANGUAGE SELECTOR -->
        <li class="nav-pref lang-selector">
            <a href="${pageContext.request.contextPath}/preferences?lang=en" class="pref-lang ${sessionScope.lang == 'en' ? 'active-lang' : ''}">EN</a>
            <a href="${pageContext.request.contextPath}/preferences?lang=fr" class="pref-lang ${sessionScope.lang == 'fr' ? 'active-lang' : ''}">FR</a>
            <a href="${pageContext.request.contextPath}/preferences?lang=ar" class="pref-lang ${sessionScope.lang == 'ar' ? 'active-lang' : ''}">AR</a>
        </li>
    </ul>
</nav>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
