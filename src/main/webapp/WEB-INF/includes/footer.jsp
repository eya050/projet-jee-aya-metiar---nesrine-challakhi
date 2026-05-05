<%-- Common Footer Fragment --%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Floating Anti-Gravity Footer -->
<div class="floating-footer-wrap reveal-on-load">
    <footer class="anti-gravity-footer">
        
        <!-- Brand Column -->
        <div class="footer-brand">
            <h2>Drive<span>Elite</span></h2>
            <p><fmt:message key="footer.brand.desc"/></p>
            <div class="footer-socials">
                <a href="#" title="X">X</a>
                <a href="#" title="Instagram">Ig</a>
                <a href="#" title="LinkedIn">In</a>
            </div>
        </div>

        <!-- Fleet Links -->
        <div class="footer-links">
            <h4><fmt:message key="footer.fleet"/></h4>
            <ul>
                <li><a href="${pageContext.request.contextPath}/cars?category=Car"><fmt:message key="footer.fleet.cars"/></a></li>
                <li><a href="${pageContext.request.contextPath}/cars?category=Truck"><fmt:message key="footer.fleet.trucks"/></a></li>
                <li><a href="${pageContext.request.contextPath}/cars?category=Motorcycle"><fmt:message key="footer.fleet.motorcycles"/></a></li>
                <li><a href="${pageContext.request.contextPath}/cars?category=Minibus"><fmt:message key="footer.fleet.minibuses"/></a></li>
            </ul>
        </div>

        <!-- Quick Links -->
        <div class="footer-links">
            <h4><fmt:message key="footer.quick"/></h4>
            <ul>
                <li><a href="${pageContext.request.contextPath}/"><fmt:message key="footer.quick.home"/></a></li>
                <li><a href="${pageContext.request.contextPath}/dashboard"><fmt:message key="footer.quick.dashboard"/></a></li>
                <li><a href="${pageContext.request.contextPath}/login"><fmt:message key="footer.quick.login"/></a></li>
                <li><a href="${pageContext.request.contextPath}/register"><fmt:message key="footer.quick.register"/></a></li>
            </ul>
        </div>

        <!-- Legal -->
        <div class="footer-links">
            <h4><fmt:message key="footer.legal"/></h4>
            <ul>
                <li><a href="#"><fmt:message key="footer.legal.privacy"/></a></li>
                <li><a href="#"><fmt:message key="footer.legal.terms"/></a></li>
                <li><a href="#"><fmt:message key="footer.legal.cookies"/></a></li>
                <li>&copy; 2026 DriveElite</li>
            </ul>
        </div>

    </footer>
</div>

</body>
</html>

<!-- reval -->

<!-- reval2 -->

<!-- reval3 -->

<!-- reval4 -->

<!-- reval5 -->
