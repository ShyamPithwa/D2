<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Student Registration</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</head>
<body class="bg-light">
<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card shadow-sm">
                <div class="card-header bg-success text-white text-center">
                    <h4 class="mb-0">Student Registration</h4>
                </div>
                <div class="card-body p-4">

                    <c:if test="${not empty requestScope.error}">
                        <div class="alert alert-danger alert-auto-dismiss">${requestScope.error}</div>
                    </c:if>

                    <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post" novalidate>
                        <div class="mb-3">
                            <label for="name" class="form-label">Full Name</label>
                            <input type="text" class="form-control" id="name" name="name" value="${param.name}" placeholder="Enter full name">
                        </div>
                        <div class="mb-3">
                            <label for="email" class="form-label">Email Address</label>
                            <input type="email" class="form-control" id="email" name="email" value="${param.email}" placeholder="you@college.edu">
                        </div>
                        <div class="mb-3">
                            <label for="password" class="form-label">Password (min 6 characters)</label>
                            <input type="password" class="form-control" id="password" name="password">
                        </div>
                        <div class="mb-3">
                            <label for="mobile" class="form-label">Mobile Number (10 digits)</label>
                            <input type="text" class="form-control" id="mobile" name="mobile" value="${param.mobile}" placeholder="9876543210">
                        </div>
                        <button type="submit" class="btn btn-success w-100">Create Account</button>
                    </form>

                    <div class="text-center mt-3">
                        <span>Already registered? </span>
                        <a href="${pageContext.request.contextPath}/login.jsp">Back to Login</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>