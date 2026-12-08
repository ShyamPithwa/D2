<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Registered Courses</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/courses">College Portal</a>
        <div class="navbar-nav me-auto">
            <a class="nav-link" href="${pageContext.request.contextPath}/courses">Available Courses</a>
            <a class="nav-link active" href="${pageContext.request.contextPath}/mycourses">My Courses</a>
        </div>
        <span class="navbar-text text-white me-3">Welcome, <strong>${sessionScope.user.name}</strong></span>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Logout</a>
    </div>
</nav>

<div class="container mt-4">
    <div class="card shadow-sm">
        <div class="card-header bg-white d-flex justify-content-between align-items-center">
            <h5 class="mb-0">My Registered Courses</h5>
            <a href="${pageContext.request.contextPath}/courses" class="btn btn-primary btn-sm">+ Browse More Courses</a>
        </div>
        <div class="table-responsive">
            <table class="table table-striped align-middle mb-0">
                <thead class="table-light">
                <tr>
                    <th>#</th>
                    <th>Course Name</th>
                    <th>Instructor</th>
                    <th>Duration</th>
                    <th>Registered On</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="reg" items="${myCourses}" varStatus="loop">
                    <tr>
                        <td>${loop.count}</td>
                        <td><strong>${reg.courseName}</strong></td>
                        <td>${reg.instructor}</td>
                        <td>${reg.duration}</td>
                        <td>${reg.registrationDate}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty myCourses}">
                    <tr>
                        <td colspan="5" class="text-center text-muted py-4">
                            You have not registered for any courses yet.
                        </td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>