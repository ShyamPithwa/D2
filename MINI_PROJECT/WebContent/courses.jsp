<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Available Courses</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/courses">College Portal</a>
        <div class="navbar-nav me-auto">
            <a class="nav-link active" href="${pageContext.request.contextPath}/courses">Available Courses</a>
            <a class="nav-link" href="${pageContext.request.contextPath}/mycourses">My Courses</a>
        </div>
        <span class="navbar-text text-white me-3">Welcome, <strong>${sessionScope.user.name}</strong></span>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Logout</a>
    </div>
</nav>

<div class="container mt-4">
    <c:if test="${not empty param.success}">
        <div class="alert alert-success alert-auto-dismiss">${param.success}</div>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert alert-danger alert-auto-dismiss">${param.error}</div>
    </c:if>
    <c:if test="${not empty requestScope.error}">
        <div class="alert alert-danger">${requestScope.error}</div>
    </c:if>

    <!-- Stream Filter & Comparator Sort Bar -->
    <div class="card shadow-sm mb-4">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/courses" method="get" class="row g-3 align-items-end">
                <div class="col-md-3">
                    <label class="form-label">Search Course / Instructor</label>
                    <input type="text" name="search" class="form-control" value="${param.search}" placeholder="e.g., Java">
                </div>
                <div class="col-md-2">
                    <label class="form-label">Duration</label>
                    <select name="duration" class="form-select">
                        <option value="">All Durations</option>
                        <option value="6 Weeks" ${param.duration eq '6 Weeks' ? 'selected' : ''}>6 Weeks</option>
                        <option value="8 Weeks" ${param.duration eq '8 Weeks' ? 'selected' : ''}>8 Weeks</option>
                        <option value="10 Weeks" ${param.duration eq '10 Weeks' ? 'selected' : ''}>10 Weeks</option>
                        <option value="12 Weeks" ${param.duration eq '12 Weeks' ? 'selected' : ''}>12 Weeks</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Sort By</label>
                    <select name="sortBy" class="form-select">
                        <option value="name" ${param.sortBy eq 'name' ? 'selected' : ''}>Course Name (A-Z)</option>
                        <option value="seats" ${param.sortBy eq 'seats' ? 'selected' : ''}>Available Seats (High-Low)</option>
                        <option value="duration" ${param.sortBy eq 'duration' ? 'selected' : ''}>Duration</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <div class="form-check mb-2">
                        <input class="form-check-input" type="checkbox" id="onlyAvailable" name="onlyAvailable" value="true"
                               ${param.onlyAvailable eq 'true' ? 'checked' : ''}>
                        <label class="form-check-label" for="onlyAvailable">Available Only</label>
                    </div>
                </div>
                <div class="col-md-2 d-flex gap-2">
                    <button type="submit" class="btn btn-primary w-100">Apply</button>
                    <a href="${pageContext.request.contextPath}/courses" class="btn btn-secondary">Reset</a>
                </div>
            </form>
        </div>
    </div>

    <!-- Courses Table -->
    <div class="card shadow-sm">
        <div class="card-header bg-white">
            <h5 class="mb-0">Available Courses</h5>
        </div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                <tr>
                    <th>Course Name</th>
                    <th>Instructor</th>
                    <th>Duration</th>
                    <th>Seat Availability</th>
                    <th>Live Check (AJAX)</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="course" items="${courses}">
                    <tr>
                        <td><strong>${course.name}</strong></td>
                        <td>${course.instructor}</td>
                        <td>${course.duration}</td>
                        <td>
                            <span id="seats-badge-${course.id}"
                                  class="badge ${course.availableSeats > 0 ? 'bg-success' : 'bg-danger'}">
                                ${course.availableSeats} / ${course.totalSeats} seats left
                            </span>
                        </td>
                        <td>
                            <button type="button"
                                    class="btn btn-outline-info btn-sm check-seats-btn"
                                    data-course-id="${course.id}"
                                    data-context="${pageContext.request.contextPath}">
                                Check Live Seats
                            </button>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${registeredCourseIds.contains(course.id)}">
                                    <span class="badge bg-secondary">Already Registered</span>
                                </c:when>
                                <c:when test="${course.availableSeats <= 0}">
                                    <button class="btn btn-danger btn-sm" disabled>Full</button>
                                </c:when>
                                <c:otherwise>
                                    <form action="${pageContext.request.contextPath}/courses" method="post" class="d-inline">
                                        <input type="hidden" name="action" value="enroll">
                                        <input type="hidden" name="courseId" value="${course.id}">
                                        <button type="submit" class="btn btn-success btn-sm">Register</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty courses}">
                    <tr>
                        <td colspan="6" class="text-center text-muted py-4">No courses match your filter criteria.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>