<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${param.title != null ? param.title : 'Cho thuê ô tô'} - CarRental</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-light site-navbar sticky-top">
    <div class="container">
        <a class="navbar-brand brand-mark" href="${pageContext.request.contextPath}/home"><span class="brand-icon"><i class="bi bi-car-front-fill"></i></span><span>Car<span class="brand-accent">Rental</span><small>DRIVE YOUR WAY</small></span></a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav" aria-label="Mở menu"><span class="navbar-toggler-icon"></span></button>
        <div class="collapse navbar-collapse" id="navbarNav">
            <ul class="navbar-nav ms-auto align-items-lg-center gap-lg-2">
                <li class="nav-item">
    <a class="nav-link"
       href="${pageContext.request.contextPath}/cart">
        <i class="bi bi-bookmark-heart"></i>
        Giỏ hàng
        <c:if test="${not empty sessionScope.savedCarIds and fn:length(sessionScope.savedCarIds) gt 0}">
            <span class="badge rounded-pill bg-primary ms-1">${fn:length(sessionScope.savedCarIds)}</span>
        </c:if>
    </a>
</li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
                <c:choose>
                    <c:when test="${sessionScope.user != null}">
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/my-rentals">Đơn thuê</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/payment-history">Lịch sử thanh toán</a></li>
                        <li class="nav-item dropdown"><a class="nav-link dropdown-toggle user-menu" href="#" data-bs-toggle="dropdown"><i class="bi bi-person-circle me-1"></i>${sessionScope.user.fullname}</a>
                            <ul class="dropdown-menu dropdown-menu-end shadow border-0">
                                <c:if test="${sessionScope.user.role == 'admin'}"><li><a class="dropdown-item" href="${pageContext.request.contextPath}/admin/dashboard"><i class="bi bi-speedometer2 me-2"></i>Trang Admin</a></li><li><hr class="dropdown-divider"></li></c:if>
                                <li><a class="dropdown-item" href="${pageContext.request.contextPath}/logout"><i class="bi bi-box-arrow-right me-2"></i>Đăng xuất</a></li>
                            </ul>
                        </li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/login">Đăng nhập</a></li>
                        <li class="nav-item ms-lg-2"><a class="btn btn-brand btn-sm px-4" href="${pageContext.request.contextPath}/register">Tạo tài khoản <i class="bi bi-arrow-right ms-1"></i></a></li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>
<main class="site-main">
