<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ include file="/WEB-INF/includes/header.jsp" %>

            <div class="container">

                <div class="page-header">
                    <h1>&#128736; Admin Panel</h1>
                    <p>Manage your employer team</p>
                </div>

                <!-- Add / Edit Employer Form -->
                <div class="admin-form">
                    <div class="admin-form-header text-center mb-2">
                        <div class="admin-form-avatar">&#128188;</div>
                        <c:choose>
                            <c:when test="${not empty editEmployer}">
                                <h3>Update Corporate Profile</h3>
                                <p class="form-subtitle">Modify credentials for ${editEmployer.firstName}
                                    ${editEmployer.lastName}</p>
                            </c:when>
                            <c:otherwise>
                                <h3>Onboard Team Member</h3>
                                <p class="form-subtitle">Provision a new account for a fleet manager</p>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <form action="${pageContext.request.contextPath}/admin" method="post" id="employerForm">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <c:if test="${not empty editEmployer}">
                            <input type="hidden" name="id" value="${editEmployer.id}" />
                        </c:if>
                        <div class="admin-grid">
                            <div class="form-group">
                                <label for="first_name">First Name</label>
                                <input type="text" id="first_name" name="first_name" required placeholder="e.g. John"
                                    value="${not empty editEmployer ? editEmployer.firstName : ''}">
                            </div>
                            <div class="form-group">
                                <label for="last_name">Last Name</label>
                                <input type="text" id="last_name" name="last_name" required placeholder="e.g. Doe"
                                    value="${not empty editEmployer ? editEmployer.lastName : ''}">
                            </div>
                            <div class="form-group">
                                <label for="email">Email</label>
                                <input type="email" id="email" name="email" required
                                    placeholder="e.g. john@driveelite.com"
                                    value="${not empty editEmployer ? editEmployer.email : ''}">
                            </div>
                            <div class="form-group">
                                <label for="password">Password</label>
                                <input type="password" id="password" name="password"
                                    placeholder="${not empty editEmployer ? 'Leave blank to keep current' : 'Enter password'}"
                                    ${empty editEmployer ? 'required' : '' }>
                            </div>
                            <div class="form-group" style="display:flex; align-items:flex-end;">
                                <c:choose>
                                    <c:when test="${not empty editEmployer}">
                                        <button type="submit" class="btn btn-primary btn-block">Update Employer</button>
                                    </c:when>
                                    <c:otherwise>
                                        <button type="submit" class="btn btn-primary btn-block">Add Employer</button>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </form>

                    <c:if test="${not empty editEmployer}">
                        <div style="margin-top: 0.5rem;">
                            <a href="${pageContext.request.contextPath}/admin" class="btn btn-cyan btn-sm">Cancel
                                Edit</a>
                        </div>
                    </c:if>
                </div>

                <!-- Employer List Table -->
                <div class="dashboard-section">
                    <h2>All Employers</h2>

                    <c:choose>
                        <c:when test="${not empty employers}">
                            <div class="table-wrapper">
                                <table id="admin-employers-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>First Name</th>
                                            <th>Last Name</th>
                                            <th>Email</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="emp" items="${employers}">
                                            <tr id="admin-employer-${emp.id}">
                                                <td>${emp.id}</td>
                                                <td>${emp.firstName}</td>
                                                <td>${emp.lastName}</td>
                                                <td>${emp.email}</td>
                                                <td>
                                                    <div class="flex-gap">
                                                        <a href="${pageContext.request.contextPath}/admin?action=edit&id=${emp.id}"
                                                            class="btn btn-cyan btn-sm" id="edit-employer-${emp.id}">
                                                            Edit
                                                        </a>
                                                        <a href="${pageContext.request.contextPath}/admin?action=delete&id=${emp.id}"
                                                            class="btn btn-danger btn-sm"
                                                            id="delete-employer-${emp.id}">
                                                            Delete
                                                        </a>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="empty-state">
                                <span class="empty-icon">&#128100;</span>
                                <p>No employers added yet.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- ============================================================
                     SECTION 3: CLIENT MANAGEMENT
                     ============================================================ -->
                <div class="dashboard-section">
                    <h2>&#128101; Client Account Management</h2>

                    <c:choose>
                        <c:when test="${not empty clients}">
                            <div class="table-wrapper">
                                <table id="admin-clients-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>First Name</th>
                                            <th>Last Name</th>
                                            <th>Email</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="client" items="${clients}">
                                            <tr>
                                                <td>${client.id}</td>
                                                <td>${client.firstName}</td>
                                                <td>${client.lastName}</td>
                                                <td>${client.email}</td>
                                                <td>
                                                    <a href="${pageContext.request.contextPath}/admin?action=deleteClient&id=${client.id}"
                                                       class="btn btn-danger btn-sm"
                                                       onclick="return confirm('Are you sure you want to delete this client?');">
                                                        Delete
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="empty-state">
                                <span class="empty-icon">&#128101;</span>
                                <p>No client accounts found.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

            </div>

            <%@ include file="/WEB-INF/includes/footer.jsp" %>

                <!-- revalidate -->

                <!-- reval -->

                <!-- reval2 -->

                <!-- reval3 -->

                <!-- reval4 -->
<!-- reval5 -->
