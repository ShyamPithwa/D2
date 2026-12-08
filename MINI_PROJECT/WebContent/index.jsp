<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${not empty sessionScope.user and sessionScope.user.role eq 'ADMIN'}">
        <c:redirect url="/admin/dashboard"/>
    </c:when>
    <c:when test="${not empty sessionScope.user}">
        <c:redirect url="/courses"/>
    </c:when>
    <c:otherwise>
        <c:redirect url="/login.jsp"/>
    </c:otherwise>
</c:choose>