<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard - Course Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/dashboard">Admin Dashboard</a>
        <div>
            <span class="navbar-text text-white me-3">Admin: <strong>${sessionScope.user.name}</strong></span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Logout</a>
        </div>
    </div>
</nav>

<div class="container mt-4 mb-5">
    <c:if test="${not empty param.success}">
        <div class="alert alert-success alert-auto-dismiss">${param.success}</div>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert alert-danger alert-auto-dismiss">${param.error}</div>
    </c:if>

    <!-- Section 1: Add New Course -->
    <div class="card shadow-sm mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0">Add New Course</h5>
        </div>
        <div class="card-body">
            <form id="addCourseForm" action="${pageContext.request.contextPath}/admin/dashboard" method="post" class="row g-3" novalidate>
                <input type="hidden" name="action" value="add">
                <div class="col-md-3">
                    <label class="form-label">Course Name</label>
                    <input type="text" id="courseName" name="name" class="form-control" placeholder="e.g., Spring Boot">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Instructor</label>
                    <input type="text" id="instructor" name="instructor" class="form-control" placeholder="e.g., Dr. K. Rao">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Duration</label>
                    <input type="text" id="duration" name="duration" class="form-control" placeholder="e.g., 8 Weeks">
                </div>
                <div class="col-md-2">
                    <label class="form-label">Total Seats</label>
                    <input type="number" id="totalSeats" name="totalSeats" class="form-control" min="1" value="30">
                </div>
                <div class="col-md-1 d-flex align-items-end">
                    <button type="submit" class="btn btn-success w-100">Add</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Section 2: Manage Courses (Update / Delete) -->
    <div class="card shadow-sm mb-4">
        <div class="card-header bg-white">
            <h5 class="mb-0">Manage Existing Courses</h5>
        </div>
        <div class="table-responsive">
            <table class="table table-bordered align-middle mb-0">
                <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>Course Name</th>
                    <th>Instructor</th>
                    <th>Duration</th>
                    <th>Total Seats</th>
                    <th>Available Seats</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="c" items="${courses}">
                    <tr>
                        <form action="${pageContext.request.contextPath}/admin/dashboard" method="post">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="id" value="${c.id}">
                            <td>${c.id}</td>
                            <td><input type="text" name="name" value="${c.name}" class="form-control form-control-sm" required></td>
                            <td><input type="text" name="instructor" value="${c.instructor}" class="form-control form-control-sm" required></td>
                            <td><input type="text" name="duration" value="${c.duration}" class="form-control form-control-sm" required></td>
                            <td style="width: 110px;"><input type="number" name="totalSeats" value="${c.totalSeats}" class="form-control form-control-sm" min="1" required></td>
                            <td style="width: 120px;"><input type="number" name="availableSeats" value="${c.availableSeats}" class="form-control form-control-sm" min="0" required></td>
                            <td class="text-nowrap">
                                <button type="submit" class="btn btn-warning btn-sm">Update</button>
                        </form>
                        <form action="${pageContext.request.contextPath}/admin/dashboard" method="post" class="d-inline"
                              onsubmit="return confirm('Delete this course?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${c.id}">
                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                        </form>
                            </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Section 3 & 4: Course-Wise Report (Streams) & All Student Registrations -->
    <div class="row g-4">
        <div class="col-md-5">
            <div class="card shadow-sm h-100">
                <div class="card-header bg-info text-dark">
                    <h5 class="mb-0">Course-Wise Registration Report</h5>
                </div>
                <div class="card-body p-0">
                    <table class="table table-striped mb-0">
                        <thead>
                        <tr>
                            <th>Course Name</th>
                            <th class="text-end">Enrolled Students</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="entry" items="${courseReport}">
                            <tr>
                                <td>${entry.key}</td>
                                <td class="text-end"><span class="badge bg-primary">${entry.value}</span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty courseReport}">
                            <tr>
                                <td colspan="2" class="text-center text-muted py-3">No enrollments recorded yet.</td>
                            </tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div class="col-md-7">
            <div class="card shadow-sm h-100">
                <div class="card-header bg-secondary text-white">
                    <h5 class="mb-0">All Student Registrations</h5>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover mb-0">
                        <thead>
                        <tr>
                            <th>Student Name</th>
                            <th>Email</th>
                            <th>Course</th>
                            <th>Date</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="reg" items="${allRegistrations}">
                            <tr>
                                <td>${reg.studentName}</td>
                                <td>${reg.studentEmail}</td>
                                <td>${reg.courseName}</td>
                                <td>${reg.registrationDate}</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty allRegistrations}">
                            <tr>
                                <td colspan="4" class="text-center text-muted py-3">No student registrations yet.</td>
                            </tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>