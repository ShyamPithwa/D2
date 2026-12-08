<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - College Course Registration</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</head>
<body class="bg-light">
<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card shadow-sm">
                <div class="card-header bg-primary text-white text-center">
                    <h4 class="mb-0">Course Registration Login</h4>
                </div>
                <div class="card-body p-4">

                    <c:if test="${not empty requestScope.error}">
                        <div class="alert alert-danger alert-auto-dismiss">${requestScope.error}</div>
                    </c:if>
                    <c:if test="${not empty param.error}">
                        <div class="alert alert-danger alert-auto-dismiss">${param.error}</div>
                    </c:if>
                    <c:if test="${not empty param.success}">
                        <div class="alert alert-success alert-auto-dismiss">${param.success}</div>
                    </c:if>

                    <form id="loginForm" action="${pageContext.request.contextPath}/login" method="post" novalidate>
                        <div class="mb-3">
                            <label for="email" class="form-label">Email Address</label>
                            <input type="email" class="form-control" id="email" name="email" placeholder="student@college.edu">
                        </div>
                        <div class="mb-3">
                            <label for="password" class="form-label">Password</label>
                            <input type="password" class="form-control" id="password" name="password" placeholder="Enter password">
                        </div>
                        <button type="submit" class="btn btn-primary w-100">Login</button>
                    </form>

                    <div class="text-center mt-3">
                        <span>New student? </span>
                        <a href="${pageContext.request.contextPath}/register.jsp">Register here</a>
                    </div>
                    <hr>
                    <small class="text-muted d-block text-center">
                        Default Admin: <strong>admin@college.edu</strong> / <strong>admin123</strong>
                    </small>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>